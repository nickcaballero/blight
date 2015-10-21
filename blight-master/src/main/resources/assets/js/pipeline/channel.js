/**
 * Created by nick.caballero on 10/17/15.
 */
define(['util', 'mozart', 'rx', 'lodash', 'knockout'], function (util, mozart, Rx, _, ko) {
    var observables = {
        onlyInts: function (o) {
            return observables.onlyNumber(parseInt)(o);
        },
        onlyNumber: function (parse) {
            return function (o) {
                return o.map(_.ary(parse, 1)).filter(_.negate(isNaN));
            };
        },
        distinctInts: function (o) {
            return observables.onlyNumber(parseInt)(o).distinctUntilChanged();
        },
        distinct: function (o) {
            return o.distinctUntilChanged();
        }
    };

    return {
        Channel: mozart('Channel', function (prototype, _f, _m, _pk) {

            prototype.init = function (title, owner, writable, stream) {
                _pk(this).title = title;
                _pk(this).owner = owner;
                _pk(this).stream = stream || new Rx.Subject();
                _pk(this).writable = writable;

                var inputs = _pk(this).inputs = ko.observableArray();
                _pk(this).inputCount = ko.computed(function () {
                    return inputs().length;
                });
                return this;
            };

            prototype.isWritable = function () {
                return _pk(this).writable;
            };

            prototype.isCurrentlyWritable = function () {
                return this.isWritable() && !this.getInputCount();
            };

            prototype.toKO = function () {
                if (this.isWritable()) {
                    return this.getStream().toKO(true);
                } else {
                    return this.getStream().toKO(false);
                }
            };

            prototype.getTitle = function () {
                return _pk(this).title;
            };

            prototype.getOwner = function () {
                return _pk(this).owner;
            };

            prototype.getStream = function () {
                return _pk(this).stream;
            };

            prototype.getInputs = function () {
                return _.pluck(_pk(this).inputs().slice(0), 'input');
            };

            prototype.getInputCount = function () {
                return _pk(this).inputCount();
            };

            prototype.bindInput = function (channel) {
                var stream = _pk(this).stream;
                _pk(this).inputs.push({
                    input: channel,
                    subscription: channel.getStream().subscribe(stream)
                });
            };

            prototype.unbindInput = function (channel) {
                var binding = _.indexOf(this.getInputs(), channel);
                if (binding != -1) {
                    binding = _pk(this).inputs.splice(binding, 1)[0];
                    if (binding.subscription) {
                        binding.subscription.dispose();
                    }
                }
            };

            prototype.unbindAll = function (channels) {
                channels = channels || this.getInputs();
                _.forEach(channels, _.bind(prototype.unbindInput, this));
            };

            prototype.accept = function (input, contained) {
                return this.getInputCount() == 0
                    ? true
                    : contained && _.find(this.getInputs(), util.exactPredicate(input));
            };

            prototype.toString = function () {
                return this.getOwner().getId() + ':' + this.getTitle();
            };

            prototype.dispose = function() {
            };
        }),
        observables: observables,
        buildObservedStream: function () {
            var subject = new Rx.Subject();
            return Rx.Subject.create(subject, _.spread(_.flow)(arguments)(subject));
        }
    };
});