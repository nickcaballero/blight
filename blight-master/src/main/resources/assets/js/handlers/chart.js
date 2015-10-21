/**
 * Created by nick.caballero on 10/17/15.
 */
define(['jquery', 'lodash', 'knockout', 'd3', 'canvasjs'], function ($, _, ko, d3) {

    'use strict';

    ko.bindingHandlers.chart = {
        init: function (element, valueAccessor) {
            var config = valueAccessor();
            var chartData = [];

            _.forOwn(config.data, (value, key) => {
                let moment = 1;
                value = _.isFunction(value) ? value : () => {
                    return {x: moment++, y: valueAccessor().data[key]}
                };
                chartData.push({
                    type: 'line',
                    name: key,
                    showInLegend: true,
                    dataPoints: [],
                    dataProvider: value,
                    samples: config.samples
                });
            });

            var chartConfig = {
                data: chartData,
                legend: {
                    verticalAlign: "top",
                    horizontalAlign: "center",
                    fontSize: 14,
                    fontWeight: "bold",
                    fontFamily: "calibri",
                    fontColor: config.fontColor
                },
                backgroundColor: config.backgroundColor,
                height: config.height,
                width: config.width
            };
            if (config.title) {
                chartConfig.title = {text: config.title};
            }
            var chart = new CanvasJS.Chart(element, chartConfig);
            $(element).data('chart', chart);
        },
        update: function (element) {
            var chart = $(element).data('chart');
            if (!chart) {
                console.debug('need to detach orphan graph');
                return;
            }
            chart.options.data.forEach(function (series) {
                series.dataPoints.push(series.dataProvider());
                if (series.dataPoints.length == series.samples) {
                    series.dataPoints.shift();
                }
            });
            chart.render();
        }
    };
});