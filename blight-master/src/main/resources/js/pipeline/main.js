/**
 * Created by nick.caballero on 10/17/15.
 */
define([
    'util',
    'knockout',
    'lodash'], function (util, ko, _) {

    'use strict';

    function portIds(channels) {
        return _.invoke(channels, 'getTitle');
    }

    function Pipeline(types) {
        var self = this;
        this.items = ko.observableArray();

        this.incomingLinks = (node) => {
            return _.reduce(node.getInputs(), (map, input) => {
                map[input.getTitle()] = _.map(input.getInputs(), (incoming) => {
                    return {
                        item: incoming.getOwner(),
                        port: incoming.getTitle()
                    }
                });
                return map;
            }, {});
        };

        this.template = (node) => node.getTemplate();

        this.position = function () {
            return ko.observable({
                x: 0,
                y: 0
            });
        };

        this.size = function () {
            return ko.observable({
                height: 10,
                width: 10
            });
        };

        this.inPorts = (item) => portIds(item.getInputs());
        this.outPorts = (item) => portIds(item.getOutputs());

        this.acceptLink = function (sp, si, tp, ti) {
            var output = si.getOutput(sp);
            var input = ti.getInput(tp);
            return input && output && input.accept(output);
        };

        this.addNode = function (module, init) {
            if (typeof module == 'object') {
                self.items.push(module);
            } else {
                require([module], function (module) {
                    var constructor = init ? module[init] : module;
                    self.items.push(new constructor());
                });
            }
        };

        this.remove = function (item) {
            _.forEach(this.items(), function (otherItem) {
                if (otherItem === item) {
                    return;
                }

                _.forEach(otherItem.getInputs(), (i) => i.unbindAll(item.getOutputs()));
            });

            _.forEach(item.getInputs(), (i) => i.unbindAll());

            item.dispose();
            self.items.remove(item);
        };

        this.link = (target, source) => target.bindInput(source);
        this.unlink = (target, source) => target.unbindInput(source);
        this.inputLinkRef = (node, type) => node.getInput(type);
        this.outputLinkRef = (node, type) => node.getOutput(type);
    }

    return {
        Pipeline: Pipeline
    }
});