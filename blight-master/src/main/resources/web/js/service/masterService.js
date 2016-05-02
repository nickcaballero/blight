define(['angular', './socketService', './nodeService', '../rpc'], function (angular) {
    let module = angular.module('masterService', ['socketService', 'nodeService']);

    module.factory('nodeMonitorService', function (nodeService) {
        function NodeMonitor(masterSocket) {
            this.nodes = [];

            nodeService.getNodes()
                // Populate nodes
                .then(nodes => {
                    nodes.forEach(node => this.addNode(node.id));
                })
                // Monitor for new nodes and leaving nodes
                .then(() => {
                    masterSocket.rpcSetup().then(data => {
                        let id = data.node.id;
                        if (data.state == 'CONNECTED') {
                            this.addNode(data.node);
                        } else {
                            this.removeNode(id);
                        }
                    })
                });
        }

        NodeMonitor.prototype.addNode = function (node) {
            this.nodes.push(nodeService.buildNode(node));
        };

        NodeMonitor.prototype.removeNode = function (id) {
            let nodeIndex = this.nodes.findIndex(n => n.id == id);
            if (nodeIndex != -1) {
                this.nodes[nodeIndex].disconnect();
                this.nodes.splice(nodeIndex, 1);
            }
        };

        return {
            /**
             * @param {WebSocket} masterSocket
             * @return {NodeMonitor}
             */
            build: function (masterSocket) {
                return new NodeMonitor(masterSocket);
            }
        }
    });

    module.factory('latchService', function ($http) {
        var latchUrl = '/api/master/latch';

        function Latch(id) {
            this.id = id;
        }

        Latch.prototype.release = function () {
            return $http.delete(latchUrl + '/' + this.id);
        };

        return {
            /**
             * @return {IPromise<Latch>}
             */
            get: function () {
                return $http.get(latchUrl).then(response => new Latch(response.data.id));
            }
        }
    });

    module.factory('masterService', function (socketService, nodeMonitorService, latchService) {
        var masterSocket = null;
        var nodeMonitor = null;


        return {
            /**
             * Get master socket
             * @return {WebSocket}
             */
            masterSocket: function () {
                return masterSocket || (masterSocket = socketService.openSocket('/master/socket'));
            },
            /**
             * Get the node monitor
             * @return {NodeMonitor}
             */
            nodeMonitor: function () {
                return nodeMonitor || (nodeMonitor = nodeMonitorService.build(this.masterSocket()));
            },
            /**
             *
             * @return {IPromise<Latch>}
             */
            latch: function () {
                return latchService.get();
            }
        }
    });
    return module;
});