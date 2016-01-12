/**
 * Created by nick.caballero on 10/19/15.
 */
define([
    'rx',
    '../node',
    '../../channel',
    'rx-time',
    'rx-aggregate'], function (Rx, node, channel) {
    var type = node.Node.subclass('Distinct', (prototype, _pof) => {
        prototype.init = function () {
            prototype.super.init.call(this);

            var out = node.addPlainOutputChannel(_pof, 'out', this, false).getStream();
            var input = channel.buildObservedStream(channel.observables.distinctInts);;

            node.addPlainInputChannel(_pof, 'in', this, true, input);

            _pof(this).disposable.add(input.subscribe(val => {
                out.onNext(val);
            }));
        };
    });
    type.getHelp = () => 'Distinct';
    return type;
});