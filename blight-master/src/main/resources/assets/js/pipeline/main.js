/**
 * Created by nick.caballero on 10/17/15.
 */
define([
    'util',
    'knockout',
    'lodash',
    './nodes/box',
    'handlers/jointDiagram'], function (util, ko, _, BoxNode) {

    function portIds(channels) {
        return _.invoke(channels, 'getTitle');
    }

    function Pipeline(boxes) {
        var self = this;
        this.boxNodes = ko.observableArray();
        this.nodes = ko.observableArray();
        boxes.subscribe(function (data) {
            self.boxNodes(_.map(_.values(data), function (box) {
                return new BoxNode(box);
            }));
        });

        this.items = ko.computed(function () {
            return [].concat(self.boxNodes(), self.nodes());
        });

        this.incomingLinks = function (node) {
            return _.reduce(node.getInputs(), function (map, input) {
                map[input.getTitle()] = _.map(input.getInputs(), function (incoming) {
                    return {
                        item: incoming.getOwner(),
                        port: incoming.getTitle()
                    }
                });
                return map;
            }, {});
        };

        this.template = function (node) {
            return node.getTemplate();
        };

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

        this.inPorts = function (item) {
            return portIds(item.getInputs());
        };

        this.outPorts = function (item) {
            return portIds(item.getOutputs());
        };

        this.acceptLink = function (sp, si, tp, ti) {
            var output = si.getOutput(sp);
            var input = ti.getInput(tp);
            return input && output && input.accept(output);
        };

        this.addNode = function (module, init) {
            require([module], function (module) {
                var constructor = init ? module[init] : module;
                self.nodes.push(new constructor());
            });
        };

        this.remove = function (item) {
            _.forEach(this.items(), function (otherItem) {
                if (otherItem === item) {
                    return;
                }

                _.forEach(otherItem.getInputs(), function (input) {
                    input.unbindAll(item.getOutputs());
                });
            });

            _.forEach(item.getInputs(), function (input) {
                input.unbindAll();
            });

            item.dispose();
            self.nodes.remove(item);
        };

        this.link = function (target, source) {
            target.bindInput(source);
        };

        this.unlink = function (target, source) {
            target.unbindInput(source)
        };

        this.inputLinkRef = function (node, type) {
            return node.getInput(type);
        };

        this.outputLinkRef = function (node, type) {
            return node.getOutput(type);
        };
    }

    return {
        Pipeline: Pipeline
    }
});