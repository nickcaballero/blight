/**
 * Created by nick.caballero on 10/20/15.
 */
define([
    'lodash',
    './util/echo',
    './util/graph',
    './util/scale',
    './util/math',
    './util/bool',
    './util/stream'], function (_, echo, graph, scale, math, bool, stream) {
    var types = {
        echo: echo,
        graph: graph
    };
    _.assign(types, scale);
    _.assign(types, math);
    _.assign(types, bool);
    _.assign(types, stream);
    return types;
});