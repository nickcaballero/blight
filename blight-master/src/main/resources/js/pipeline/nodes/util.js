/**
 * Created by nick.caballero on 10/20/15.
 */
define([
    'lodash',
    './util/echo',
    './util/clock',
    './util/scale',
    './util/math',
    './util/bool',
    './util/stream'], function (_, echo, clock, scale, math, bool, stream) {
    var types = {
        echo: echo,
        clock: clock,
        distinct: stream
    };
    _.assign(types, _.mapKeys(scale, function (v, k) {
        return k;
    }));
    _.assign(types, math);
    _.assign(types, bool);
    return types;
});