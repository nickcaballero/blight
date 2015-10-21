/**
 * Created by nick.caballero on 10/19/15.
 */
define([
    'rx',
    '../node',
    '../../channel',
    'rx-time',
    'rx-aggregate'], function (Rx, node, channel) {
    var type = node.Node.subclass('Echo', (prototype, _pof) => {
        prototype.init = function () {
            prototype.super.init.call(this);

            var tickStream = node.addPlainOutputChannel(_pof, 'out', this, false).getStream();
            var valueStream = channel.buildObservedStream(channel.observables.distinct);
            var rateStream = channel.buildObservedStream(channel.observables.distinctInts);

            node.addPlainInputChannel(_pof, 'value', this, true, valueStream);
            node.addPlainInputChannel(_pof, 'rate', this, true, rateStream);

            var intervalDisposable = new Rx.SerialDisposable();
            var lastValue = undefined;

            var disposable = Rx.Observable.combineLatest(valueStream, rateStream, (value, rate) => {
                lastValue = value;
                return rate;
            }).distinctUntilChanged().subscribe(val => {
                var subscription = Rx.Observable.interval(val).subscribe(() => tickStream.onNext(lastValue));
                intervalDisposable.setDisposable(subscription);
            });

            _pof(this).disposable.add(intervalDisposable);
            _pof(this).disposable.add(disposable);
        };
    });
    type.getHelp = () => 'Replay a value over output channel at a specific rate';
    return type;
});