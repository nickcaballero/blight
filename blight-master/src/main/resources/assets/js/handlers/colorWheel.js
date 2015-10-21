/**
 * Created by nick.caballero on 10/17/15.
 */
define([
    'jquery',
    'knockout',
    'lodash',
    'd3',
    'colorWheel'],function($, ko, _, d3) {

    var colorScale = d3.scale.linear().domain([0, 255]).range([0, 100]);

    ko.bindingHandlers.colorWheel = {
        init: function (element, valueAccessor, allBindings, viewModel, bindingContext) {
            $(element).html('');
            var data = valueAccessor();
            var cw = Raphael.colorwheel(element, 150);
            cw.color('#F00');
            cw.onchange(_.throttle(function (color) {
                data.red(colorScale(color.r));
                data.green(colorScale(color.g));
                data.blue(colorScale(color.b));
            }, 100));

            $(element).data('cw', cw);
        },
        update: function (element, valueAccessor, allBindings, viewModel, bindingContext) {
            var data = valueAccessor();
            var cw = $(element).data('cw');
            cw.color(d3.rgb(colorScale.invert(data.red()),
                colorScale.invert(data.green()),
                colorScale.invert(data.blue())).toString());
        }
    };
});