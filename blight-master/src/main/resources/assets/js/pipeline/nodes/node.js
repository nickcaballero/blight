/**
 * Created by nick.caballero on 10/17/15.
 */
define([
    'mozart',
    'knockout',
    'util',
    '../channel',
    'text!./templates/basic.html'], function (mozart, ko, util, channel, defaultTemplate) {

    function validateOwner(channel, node) {
        if (channel.getOwner() !== node) {
            throw new Error('Channel owned by another node');
        }
    }

    function getChannelByTitle(channels, title) {
        return _.find(channels, function (input) {
            return input.getTitle() == title;
        });
    }

    function makeChannelForAdder(offset, allArgs) {
        var args = [null];
        args.push.apply(args, Array.prototype.slice.call(allArgs, offset));
        return new (Function.prototype.bind.apply(channel.Channel, args));
    }

    return {
        Node: mozart('Node', function (prototype, _pof, _pom, _pif) {

            prototype.init = function (template) {
                _pif(this).inputs = [];
                _pif(this).outputs = [];
                _pif(this).template = (template || defaultTemplate).replace(/>\s+</ig, '><');

                _pof(this).disposable = new Rx.CompositeDisposable();
            };

            _pom.addInput = function (input) {
                validateOwner(input, this);
                _pif(this).inputs.push(input);
                return input;
            };

            _pom.addOutput = function (output) {
                validateOwner(output, this);
                _pif(this).outputs.push(output);
                return output;
            };

            prototype.getInputs = function () {
                return _pif(this).inputs.slice(0);
            };

            prototype.getInput = function (name) {
                return getChannelByTitle(_pif(this).inputs, name);
            };

            prototype.getOutput = function (name) {
                return getChannelByTitle(_pif(this).outputs, name);
            };

            prototype.getOutputs = function () {
                return _pif(this).outputs.slice(0);
            };

            prototype.getTemplate = function () {
                return _pif(this).template;
            };

            prototype.getName = function () {
                return this.__proto__.constructor.name;
            };

            prototype.getHelp = function () {
                return (this.__proto__.constructor.getHelp || _.noop)();
            };

            prototype.isRemovable = function () {
                return true;
            };

            prototype.dispose = function () {
                var disposables = _.flatten([
                    this.getInputs(),
                    this.getOutputs()]);
                disposables.push(_pof(this).disposable);
                _.invoke(disposables, 'dispose');
            };
        }),
        addPlainInputChannel: function (_pof, name, instance) {
            var chan = makeChannelForAdder(1, arguments);
            _pof(instance).addInput.call(instance, chan);
            return chan;
        },
        addPlainOutputChannel: function (_pof, name, instance) {
            var chan = makeChannelForAdder(1, arguments);
            _pof(instance).addOutput.call(instance, chan);
            return chan;
        },
        addInputChannel: function (instance, _pof, name, stream, process) {
            var chan = new channel.Channel(name, instance);
            if (stream) {
                util.bindStreams(chan.getStream(), stream, process);
            }
            _pof(instance).addInput.call(instance, chan);
            return chan;
        },
        addOutputChannel: function (instance, _pof, name, stream, process) {
            var chan = new channel.Channel(name, instance);
            if (stream) {
                util.bindStreams(stream, chan.getStream(), process);
            }
            _pof(instance).addOutput.call(instance, chan);
            return chan;
        }
    };
});