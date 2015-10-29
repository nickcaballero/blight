/**
 * Created by nick.caballero on 10/19/15.
 */
define([
    'knockout',
    'lodash',
    './../node',
    './common',
    'https://www.kimonolabs.com/api/2q1n0ybs?apikey=bs6Z7qnVregXy6niLV0diRQVCphRIXfZ&callback=define'
], function (ko, _, node, common, docs) {

    var xVar = 'x'.charCodeAt(0);

    var nodeTypes = [];

    // Derive math from Math object
    Object.getOwnPropertyNames(Math).forEach((name) => {
        var mathFn = Math[name];
        if (_.isFunction(mathFn) && mathFn.length) {
            var nodeType = common.buildFnType('Math', name, mathFn, xVar);
            var doc = _.find(docs.results.collection1, (item) => item.title.indexOf('Math.' + name) != -1);
            nodeType.getHelp = () => {
                var d = doc && doc.description;
                return d ? _.isArray(d) ? d.join(' ') : d : '';
            };
            nodeType.getCategory = () => 'math.adv';
            nodeTypes[name] = nodeType;
        }
    });

    // Build basic math operations
    _.forOwn({
        sum: (a, b) => a + b,
        sub: (a, b) => a - b,
        mul: (a, b) => a * b,
        div: (a, b) => a / b,
        mod: (a, b) => a % b,
        gt: (a, b) => a > b ? 1 : 0,
        lt: (a, b) => a < b ? 1 : 0,
        ge: (a, b) => a >= b ? 1 : 0,
        le: (a, b) => a <= b ? 1 : 0,
        eq: (a, b) => a == b ? 1 : 0
    }, (mathFn, name) => {
        var nodeType = common.buildFnType('Math', name, mathFn);
        nodeType.getHelp = () => 'Basic ' + name + ' function: ' + mathFn;
        nodeType.getCategory = () => 'math.op';
        nodeTypes[name] = nodeType;
    });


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

    return nodeTypes;
});