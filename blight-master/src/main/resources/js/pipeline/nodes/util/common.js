/**
 * Created by nick.caballero on 10/21/15.
 */
define(['lodash', 'rx', './../node', 'pipeline/channel'], (_, Rx, node, channel) => {

    var aVar = 'a'.charCodeAt(0);

    return {
        buildFnType: (prefix, name, mathFn, startVar) => {
            startVar = startVar || aVar;
            return node.Node.subclass(prefix + _.capitalize(name), (prototype, _pof, _pom, _pif) => {
                prototype.init = function () {
                    prototype.super.init.call(this);

                    var streams = _.times(mathFn.length, (t => {
                        var stream = channel.buildObservedStream(channel.observables.onlyNumber(parseFloat));
                        var varName = String.fromCharCode(startVar + t);
                        node.addPlainInputChannel(_pof, varName, this, true, stream);
                        return stream;
                    }));

                    var outStream = node.addPlainOutputChannel(_pof, 'out', this, false).getStream();
                    _pof(this).disposable.add(
                        Rx.Observable.combineLatest.apply(null, streams.concat(mathFn)).subscribe(outStream));
                };

                prototype.getName = function () {
                    return name;
                };
            });
        }
    }
});