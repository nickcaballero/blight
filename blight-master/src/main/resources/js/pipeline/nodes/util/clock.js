/**
 * Created by nick.caballero on 10/19/15.
 */
define([
    'rx',
    '../node',
    '../../channel',
    'rx-time',
    'rx-aggregate'], function (Rx, node, channel) {
    var type = node.Node.subclass('Clock', (prototype, _pof) => {
        prototype.init = function () {
            prototype.super.init.call(this);

            var tickStream = node.addPlainOutputChannel(_pof, 'out', this, false).getStream();
            var resetStream = channel.buildObservedStream(channel.observables.onlyInts);
            var rateStream = channel.buildObservedStream(channel.observables.distinctInts);

            node.addPlainInputChannel(_pof, 'reset', this, true, resetStream);
            node.addPlainInputChannel(_pof, 'rate', this, true, rateStream);

            var intervalDisposable = new Rx.SerialDisposable();
            var value = undefined;

            // Reset value
            _pof(this).disposable.add(resetStream.subscribe(val => {
                value = val;
            }));

            _pof(this).disposable.add(rateStream.distinctUntilChanged().subscribe(val => {
                var subscription = Rx.Observable.interval(val).subscribe(() => tickStream.onNext(++value));
                intervalDisposable.setDisposable(subscription);
            }));

            _pof(this).disposable.add(intervalDisposable);
        };
    });
    type.getHelp = () => 'A clock';
    return type;
});