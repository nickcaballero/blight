/**
 * Created by nick.caballero on 10/17/15.
 */
define([
    'knockout',
    'util',
    'lodash',
    'rx',
    './node',
    '../channel'], function (ko, util, _, Rx, node, channel) {

    function configureColor(instance, _pof, _pif) {
        var names = ['red', 'green', 'blue'];
        _.forEach(names, function (name) {
            node.addPlainInputChannel(_pof, name, instance, true, channel.buildObservedStream(channel.observables.onlyInts));
        });

        ko.computed(function () {
            var socket = _pif(instance).socket;
            if (socket) {
                names.forEach(function (color) {
                    util.socketRequest(socket, 'color', {
                        color: color.toUpperCase(),
                        value: _pif(instance)[color]() || 0
                    })
                });
            }
        });
    }

    function configureAttitude(instance, _pof, _pif) {
        var names = {
            roll: 'attitude.roll',
            pitch: 'attitude.pitch',
            yaw: 'attitude.yaw',
            altitude: 'attitude.altitude'
        };

        _.forOwn(names, function (v, k) {
            var channel = node.addPlainOutputChannel(_pof, k, instance);
            _pif(instance).incoming.subscribe(function (data) {
                var result;
                with (data) {
                    result = eval(v);
                }
                channel.getStream().onNext(result);
            });
        });
    }

    return node.Node.subclass('BoxNode', function (prototype, _pof, _pom, _pif) {

        prototype.init = function (box) {
            prototype.super.init.call(this);

            _pif(this).box = box;
            _pif(this).incoming = new Rx.Subject();

            configureColor(this, _pof, _pif);
            configureAttitude(this, _pof, _pif);
        };

        prototype.connect = function () {
            var self = this;

            var socket = _pif(self).socket = new WebSocket("ws://" + location.host + "/node/socket/" + self.getId());
            socket.onmessage = function (event) {
                _pif(self).incoming.onNext(JSON.parse(event.data));
            };

            util.socketRequest(socket, 'consume', {
                rate: 50,
                types: ['ATTITUDE']
            });
        };

        prototype.getId = function () {
            return _pif(this).box.id;
        };

        prototype.getName = function () {
            return 'BOX ' + this.getId();
        };

        prototype.isRemovable = function () {
            return false;
        };
    });
});