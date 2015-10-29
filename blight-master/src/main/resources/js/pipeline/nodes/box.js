/**
 * Created by nick.caballero on 10/17/15.
 */
define(['knockout',
    'util',
    'lodash',
    'rx',
    './node',
    '../channel'], function (ko, util, _, Rx, node, channel) {

    'use strict';

    function configureColor(instance, _pof, _pif) {
        var names = ['red', 'green', 'blue'];
        var observer = channel.observables.onlyInts;
        var streams = names
            .map((i) =>  node.addPlainInputChannel(_pof, i, instance, true, channel.buildObservedStream(observer)))
            .map((ch) => ch.getStream());

        Rx.Observable.combineLatest.apply(Rx.Observable, streams.concat((r, g, b) => {
            return util.socketRequest('color', _.map([r, g, b], (v, i) => {
                return {
                    value: v,
                    color: names[i].toUpperCase()
                }
            }));
        })).subscribe(_pif(instance).outgoing);

        streams.forEach((s) => s.onNext(0));
    }

    function configureAttitude(instance, _pof, _pif) {
        var names = {
            roll: 'attitude.roll',
            pitch: 'attitude.pitch',
            yaw: 'attitude.yaw',
            altitude: 'attitude.altitude'
        };

        _.forOwn(names, function (expression, name) {
            var channel = node.addPlainOutputChannel(_pof, name, instance);
            _pof(instance).disposable.add(_pif(instance).incoming.subscribe((data) =>
                channel.getStream().onNext(_.result(data, expression))));
        });
    }

    return node.Node.subclass('BoxNode', function (prototype, _pof, _pom, _pif) {

        prototype.init = function (box, incoming, outgoing) {
            prototype.super.init.call(this);

            _pif(this).box = box;
            _pif(this).outgoing = outgoing;
            var localIncoming = _pif(this).incoming = new Rx.Subject();

            configureColor(this, _pof, _pif);
            configureAttitude(this, _pof, _pif);

            _pof(this).disposable.add(incoming.subscribe(localIncoming));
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