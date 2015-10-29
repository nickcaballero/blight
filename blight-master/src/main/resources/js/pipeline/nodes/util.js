/**
 * Created by nick.caballero on 10/20/15.
 */
define([
    'lodash',
    './util/echo',
    './util/scale',
    './util/math',
    './util/bool',
    './util/stream'], function (_, echo, scale, math, bool, stream) {
    var types = {
        echo: echo
    };
    _.assign(types, _.mapKeys(scale, function (v, k) {
        return 'scale.' + k;
    }));
    _.assign(types, math);
    _.assign(types, bool);
    _.assign(types, stream);
    return types;
});