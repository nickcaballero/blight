require(['jquery', 'knockout', 'lodash', 'raphael', 'd3', 'three', 'colorWheel', 'canvasjs'], function ($, ko, _, Raphael, d3, THREE) {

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

    function averaging(limit) {
        var values = [];
        return function (value) {
            if (values.length == limit) {
                values.shift();
            }
            values.push(value);
            return d3.mean(values);
        }
    }

    var rollScale = d3.scale.linear().domain([-90, 90]).range([0, Math.PI]);
    var pitchScale = d3.scale.linear().domain([-180, 180]).range([0, 2 * Math.PI]);
    var yawScale = d3.scale.linear().domain([0, 360]).range([0, 2 * Math.PI]);
    var threeColorScale = d3.scale.linear().domain([0, 100]).range([0, 1]);

    ko.bindingHandlers.cube = {
        update: function (element, valueAccessor, allBindings, viewModel, bindingContext) {
            $(element).html('');

            var data = valueAccessor();
            var scene = new THREE.Scene();
            var camera = new THREE.PerspectiveCamera(50, 1, 1, 10000);

            var renderer = new THREE.WebGLRenderer();
            renderer.setSize(250, 250);
            element.appendChild(renderer.domElement);

            var geometry = new THREE.BoxGeometry(100, 100, 100, 10, 10, 10);
            var material = new THREE.MeshBasicMaterial({color: 0xfffff, wireframe: true});
            var cube = new THREE.Mesh(geometry, material);
            scene.add(cube);
            camera.position.z = 0;
            camera.position.x = -250;
            camera.lookAt(cube.position);

            function render() {
                requestAnimationFrame(render);
                cube.rotation.x = -rollScale(data.roll.peek());
                cube.rotation.y = pitchScale(data.pitch.peek());
                //cube.rotation.z = yawScale(data.yaw.peek());
                cube.material.color.r = threeColorScale(data.red.peek());
                cube.material.color.g = threeColorScale(data.green.peek());
                cube.material.color.b = threeColorScale(data.blue.peek());
                renderer.render(scene, camera);
            }

            render();
        }
    };

    ko.bindingHandlers.chart = {
        init: function (element, valueAccessor) {
            var config = valueAccessor();
            var chartData = [];

            _.forOwn(config.data, function (value, key) {
                value = _.isFunction(value) ? value : function () {
                    return valueAccessor().data[key];
                };
                chartData.push({
                    type: 'line',
                    name: key + ' μ',
                    showInLegend: true,
                    dataPoints: [],
                    dataProvider: _.flow(value, averaging(10)),
                    samples: config.samples
                });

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
                    fontColor: "dimGrey"
                },
                width: config.width
            };
            if (config.title) {
                chartConfig.title = {text: config.title};
            }
            var chart = new CanvasJS.Chart(element, chartConfig);

            $(element).data('chart', chart);
            $(element).height(400);
        },
        update: function (element) {
            var chart = $(element).data('chart');
            chart.moment = chart.moment + 1 || 1;
            chart.options.data.forEach(function (series) {
                var data = series.dataProvider();
                series.dataPoints.push({
                    x: chart.moment,
                    y: data
                });
                if (series.dataPoints.length == series.samples) {
                    series.dataPoints.shift();
                }
            });
            chart.render();
        }
    };

    var vm = {};
    vm.nodes = ko.observableArray();
    vm.master = {
        red: ko.observable(100),
        green: ko.observable(),
        blue: ko.observable()
    };

    ko.computed(function () {
        var nodes = vm.nodes() || [];
        _.forOwn(vm.master, function (value, key) {
            value = value();
            nodes.forEach(function (node) {
                node[key](value);
            });
        });
    });

    vm.reload = function () {
        vm.nodes.removeAll();
        $.ajax({
            url: '/node',
            dataType: 'json',
            success: function (data) {
                var nodes = vm.nodes();
                data.forEach(function (node) {
                    node.socket = ko.observable();
                    node.lastReading = ko.observable();

                    node.red = ko.observable();
                    node.green = ko.observable();
                    node.blue = ko.observable();

                    node.roll = ko.observable(0);
                    node.pitch = ko.observable(0);
                    node.yaw = ko.observable(0);

                    // Colors
                    ko.computed(function () {
                        var socket = node.socket();
                        if (socket) {
                            ['red', 'green', 'blue'].forEach(function (color) {
                                socketRequest(socket, 'color', {
                                    color: color.toUpperCase(),
                                    value: node[color.toLowerCase()]() || 0
                                })
                            });
                        }
                    });

                    // Attitude request
                    node.socket.subscribe(function (socket) {
                        if (socket) {
                            socketRequest(socket, 'consume', {
                                rate: 50,
                                types: ['ATTITUDE', 'ACCELEROMETER', 'MAGNETOMETER']
                            });
                        }
                    });

                    // Attitude reading
                    node.lastReading.subscribe(function (data) {
                        var attitude = data.attitude;
                        node.roll(attitude.roll);
                        node.pitch(attitude.pitch);
                        node.yaw(attitude.yaw);
                    });


                    ['accelerometer', 'magnetometer'].forEach(function (item) {
                        node[item] = {
                            x: ko.observable(),
                            y: ko.observable(),
                            z: ko.observable()
                        };
                        node.lastReading.subscribe(function (data) {
                            node[item].x(data.raw[item].reading.x);
                            node[item].y(data.raw[item].reading.y);
                            node[item].z(data.raw[item].reading.z);
                        });
                        console.log(item);
                    });

                    nodes.push(node);
                });
                vm.nodes.valueHasMutated();
            }
        })
    };

    vm.connectToNode = function (node) {
        var socket = new WebSocket("ws://" + location.host + "/node/socket/" + node.id);
        socket.onmessage = function (event) {
            var reading = JSON.parse(event.data);
            node.lastReading(reading);
        };
        socket.onopen = function () {
            node.socket(socket);
        };
    };

    function socketRequest(socket, type, data) {
        socket.send(type + '|' + JSON.stringify(data));
    }

    ko.applyBindings(vm);
})
;