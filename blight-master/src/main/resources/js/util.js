/**
 * Created by nick.caballero on 10/17/15.
 */
define(['lodash', 'rx', 'knockout'], function (_, Rx, ko) {

    'use strict';

    ko.observable.fn.toggler = function () {
        return () => this(!this());
    };

    Rx.Observable.prototype.toKO = function (writable, notify) {
        var self = this;
        writable = !!writable;
        notify = !!notify;

        var key = [];
        key.push('w', writable);
        key.push('n', notify);
        if (self.__ko && self.__ko[key]) {
            return self.__ko[key];
        }

        var value = ko.observable(), subscription, initialized = false;
        var configuration = {
            deferEvaluation: true
        };
        configuration.read = function () {
            if (!initialized) {
                initialized = true;
                subscription = self.subscribe(function (data) {
                    value(data);
                });
            }
            return value();
        };
        if (writable) {
            configuration.write = function (val) {
                if(!initialized) {
                    value(val);
                }
                self.onNext(val);
            }
        }
        var computed = ko.computed(configuration);
        computed.dispose = _.wrap(computed.dispose, function (fn) {
            fn();
            if (subscription) {
                subscription.dispose();
            }
            delete self.__ko[key];
        });

        if (notify) {
            computed.extend({notify: 'always'});
            value.extend({notify: 'always'});
        }

        return (self.__ko || (self.__ko = {}))[key] = computed;
    };

    return {
        socketRequest: (type, data) => type + '|' + JSON.stringify(data),
        bindStreams: function (incoming, outgoing, process) {
            process = process || _.identity;
            incoming.subscribe(function (data) {
                outgoing.onNext(process(data));
            });
        },
        merge: function (things, mapOfThings, setter) {
            setter = setter || _.noop;
            _.forEach(things, function (thing) {
                if (!mapOfThings[thing.id]) {
                    mapOfThings[thing.id] = setter(thing);
                }
            });
            _.forOwn(mapOfThings, function (v, k) {
                if (!_.find(things, {id: parseInt(k)})) {
                    delete mapOfThings[k];
                }
            });
        },
        exactPredicate: function (expect) {
            return function (actual) {
                return expect === actual;
            };
        }
    }
});