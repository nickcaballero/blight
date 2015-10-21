/**
 * Created by nick.caballero on 10/17/15.
 */
define([
    'util',
    'lodash',
    'd3',
    '../node',
    '../../channel'], function (util, _, d3, node, channel) {

    /**
     * Helper function to build a pair of channels suffixed by l and h
     *
     * @param prefix
     * @param _pof
     * @return {*[]}
     */
    function addChannel(prefix, _pof) {
        return [
            node.addPlainInputChannel(_pof, prefix + 'l', this, true),
            node.addPlainInputChannel(_pof, prefix + 'h', this, true)
        ];
    }

    /**
     * Basic Scale type that configures domain and range inputs
     */
    var basicScaleType = node.Node.subclass('Scale', (prototype, _pof) => {
        prototype.init = function (channels, scaleFn) {
            prototype.super.init.call(this);

            channels = channels || [];
            _.forEach(channels, _pof(this).addInput.bind(this));
            channels.push.apply(channels, addChannel.call(this, 'd', _pof));
            channels.push.apply(channels, addChannel.call(this, 'r', _pof));

            var incoming = node.addPlainInputChannel(_pof, 'in', this, true).getStream();
            var outgoing = node.addPlainOutputChannel(_pof, 'out', this).getStream();

            var streams = _.invoke(channels, 'getStream');
            var scale = Rx.Observable.combineLatest.apply(Rx.Observable, streams.concat([scaleFn]));

            _.pof(this).disposable.add(scale);
            _.pof(this).disposable.add(Rx.Observable.combineLatest(scale, incoming, (s, v) => s(v)).subscribe(outgoing))
        };
    });

    var scaleTypes = {};

    /**
     * Helper function to generate a scale type of name, additional channels, and a function that builds the scale function
     *
     * @param name
     * @param channelNames
     * @param scaleFn
     */
    function makeScale(name, channelNames, scaleFn) {
        var linearType = basicScaleType.subclass(_.capitalize(name) + 'Scale', (prototype) => {
            prototype.init = function () {
                var channels = _.map(channelNames, n => new channel.Channel(n, this, true));
                prototype.super.init.call(this, channels, scaleFn);
            };
        });
        linearType.getHelp = () => 'See d3 for ' + name;
        linearType.getCategory = () => 'scale';
        scaleTypes[name] = linearType;
    }

    makeScale('linear', [], (dl, dh, rl, rh) => d3.scale.linear().domain([dl, dh]).range([rl, rh]));
    makeScale('pow', ['pow'], (pow, dl, dh, rl, rh) => d3.scale.pow().domain([dl, dh]).range([rl, rh]).exponent(pow));
    makeScale('log', ['base'], (base, dl, dh, rl, rh) => d3.scale.log().domain([dl, dh]).range([rl, rh]).base(base));

    return scaleTypes;
});