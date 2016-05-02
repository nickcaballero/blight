define(['angular', './socketService'], function (angular) {
    let module = angular.module('nodeService', ['socketService']);
    module.factory('nodeService', function ($http, socketService) {

        var nodeUrl = '/node';

        function Node(node) {
            this.id = node.id;
            // if (initSocket) {
            //     this.socket = socketService.openSocket('/node/socket/' + id);
            // }
        }

        /**
         * Send script to node
         *
         * @param {string} script
         * @param {string} latch
         * @return {angular.IPromise}
         */
        Node.prototype.sendScript = function (script, latch) {
            return $http.post(nodeUrl + '/' + this.id + '/script', {
                script: script,
                latch: latch
            });
        };

        return {
            /**
             * @param node
             * @return {Node}
             */
            buildNode: function (node) {
                return new Node(node);
            },
            /**
             * @return {angular.IPromise<Node[]>}
             */
            getNodes: function () {
                return $http.get(nodeUrl).then(response => {
                    return response.data.map(node => this.buildNode(node))
                });
            }
        }
    });
    return module;
});