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
        var nodeType = common.buildFnType(name, boolFn);
        nodeType.getHelp = () => 'Basic ' + name + ' function: ' + boolFn;
        nodeType.getCategory = () => 'bool.op';
        nodeTypes[name] = nodeType;
    });

    var gateType = node.Node.subclass('Gate', (prototype, _pof) => {
        prototype.init = function () {
            prototype.super.init.call(this);

            var ifStream = node.addPlainInputChannel(_pof, 'if', this, true,
                channel.buildObservedStream(channel.observables.distinctInts)).getStream();
            var thenStream = node.addPlainInputChannel(_pof, 'then', this, true).getStream();
            var elseStream = node.addPlainInputChannel(_pof, 'else', this, true).getStream();
            var outStream = node.addPlainOutputChannel(_pof, 'out', this, false).getStream();

            var satisfied = false;
            var thenValue = undefined;
            var elseValue = undefined;
            _pof(this).disposable.add(thenStream.subscribe(v=> {
                thenValue = v;
                if (satisfied) {
                    outStream.onNext(v);
                }
            }));
            _pof(this).disposable.add(elseStream.subscribe(v=> {
                elseValue = v;
                if (!satisfied) {
                    outStream.onNext(v);
                }
            }));

            _pof(this).disposable.add(ifStream
                .distinctUntilChanged()
                .subscribe(v=> {
                    satisfied = !!v;
                    outStream.onNext(satisfied ? thenValue : elseValue);
                }));
        };
    });
    gateType.getHelp = () => 'Basic logic gate';
    gateType.getCategory = () => 'bool.op';
    nodeTypes.gate = gateType;

    return nodeTypes;
});