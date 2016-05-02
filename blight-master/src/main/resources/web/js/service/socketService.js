define(['angular'], function (angular) {
    let module = angular.module('socketService', []);
    let socketPrefix = (location.protocol == 'https:' ? 'wss' : 'ws') + '://' + location.host;
    module.factory('socketService', function () {
        return {
            /**
             * @param url
             * @return {WebSocket}
             */
            openSocket: function (url) {
                return new WebSocket(socketPrefix + url);
            }
        }
    });
    return module;
});