define(['angular', 'cola', '../directives/virtualNodeDirective'], function (angular, cola) {
    var module = angular.module('virtualNodeService', ['virtualNodeDirective']);
    module.factory('virtualNodeService', function () {

        let workerScriptSetup = function (global) {
            global.node = {
                led: function (color, value) {
                    postMessage(JSON.stringify({
                        method: 'led',
                        arguments: Array.prototype.slice.call(arguments, 0)
                    }));
                }
            };
        };


        function VirtualNode($scope) {
            this.state = {
                led: {
                    red: 0,
                    green: 0,
                    blue: 0
                },
                position: {
                    x: 0,
                    y: 0,
                    z: 0
                }
            };
            this.$scope = $scope;
        }

        VirtualNode.prototype.led = function (color, value) {
            this.state.led[color] = value;
            this.$scope.$digest();
        };

        VirtualNode.prototype.compile = function (script) {
            return () => {
                let scriptSetup = 'var __setup = ' + workerScriptSetup.toString() + ';\n__setup(this);\n';
                let blob = new Blob([scriptSetup + script], {type: 'text/javascript'});

                let worker = new Worker(URL.createObjectURL(blob));
                worker.onmessage = (e) => {
                    let data = JSON.parse(e.data);
                    if (this[data.method]) {
                        this[data.method].apply(this, data.arguments);
                    }
                };

                this.script = {
                    destroy: () => {
                        worker.terminate();
                    }
                };
            };
        };

        VirtualNode.prototype.stop = function () {
            this.script && this.script.destroy();
            this.script = null;
        };

        return {
            build: function ($scope) {
                return new VirtualNode($scope);
            },
            /**
             * @param {Array<VirtualNode>} virtualNodes
             */
            layout: function (virtualNodes) {
                let layout = new cola.Layout3D([{}].concat(virtualNodes.map((n) => {
                    return n.state.position;
                })), virtualNodes.map((n, i) => {
                    return {
                        source: 0,
                        target: i + 1
                    };
                }), 4);
                layout.start(10);

                var x = layout.result[0], y = layout.result[1], z = layout.result[2];

                return () => {
                    var state = layout.tick();
                    if (state != 0 && Math.abs(state) > 1e-8) {
                        virtualNodes.forEach((n, i) => {
                            n.state.position.x = x[i + 1];
                            n.state.position.y = y[i + 1];
                            n.state.position.z = z[i + 1];
                        });
                        return true;
                    } else {
                        return false;
                    }
                };
            }
        }
    });
    return module;
});