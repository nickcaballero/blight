/**
 * Created by nick.caballero on 10/21/15.
 */
define(['lodash', 'rx', './common', '../node', 'pipeline/channel'], (_, Rx, common, node, channel) => {
    var nodeTypes = {};

    // Build basic logic operations
    _.forOwn({
        and: (a, b) => a && b ? 1 : 0,
        or: (a, b) => a || b ? 1 : 0
    }, (boolFn, name) => {
        var nodeType = common.buildFnType('Bool', name, boolFn);
        nodeType.getHelp = () => 'Basic ' + name + ' function: ' + boolFn;
        nodeType.getCategory = () => 'bool.op';
        nodeTypes[name] = nodeType;
    });

    var gateType = node.Node.subclass('Gate', (prototype, _pof) => {
        prototype.init = function () {
            prototype.super.init.call(this);

            var ifStream = node.addPlainInputChannel(_pof, 'if', this, true,
                channel.buildObservedStream(channel.observables.distinctInts)).getStream();
            var valueStream = node.addPlainInputChannel(_pof, 'value', this, true).getStream();
            var outStream = node.addPlainOutputChannel(_pof, 'out', this, true).getStream();

            var disposable;

            _pof(this).disposable.add(ifStream
                .distinctUntilChanged()
                .subscribe(v => {
                    if (v) {
                        disposable = valueStream.subscribe(outStream);
                    } else if (disposable) {
                        disposable.dispose();
                    }
                }));
        };
    });
    gateType.getHelp = () => 'Basic logic gate';
    gateType.getCategory = () => 'bool.op';
    nodeTypes.gate = gateType;

    return nodeTypes;
});