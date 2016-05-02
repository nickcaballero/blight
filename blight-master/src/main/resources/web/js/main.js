require(['jquery', 'angular', 'lodash', 'angular-ace',
    './service/masterService', './service/editorService', './service/virtualNodeService'], function ($, angular) {
    var app = angular.module('app', ['masterService', 'editorService', 'virtualNodeService', 'ui.ace']);

    var initialScript =
        `var colors = ['red','green','blue'];
var randomNumber = Math.floor(Math.random() * 3);
var randomColor = colors[randomNumber];

colors.forEach(color => node.led(color, 0));
node.led(randomColor, 100);`;

    app.controller('MainController', function ($scope, masterService, virtualNodeService, editorService) {
        $scope.nodeMonitor = masterService.nodeMonitor();
        $scope.virtualNodes = [];

        $scope.testScript = () => {
            $scope.stopTest();
            $scope.virtualNodes.forEach(node => {
                setTimeout(node.compile($scope.script), 1);
            });
        };

        $scope.stopTest = () => {
            $scope.virtualNodes.forEach(node => node.stop());
        };

        $scope.publish = () => {
            masterService.latch()
                .then(latch =>
                    $scope.nodeMonitor.nodes.forEach(node => node.sendScript($scope.script, latch.id))
                )
                .finally(latch => latch.release());
        };

        $scope.layoutVirtualNodes = () => {
            let layout = virtualNodeService.layout($scope.virtualNodes);
            let frame = 0;
            $scope.virtualNodes.animate = () => {
                let stop = !layout();
                if (stop) {
                    delete $scope.virtualNodes.animate;
                }
                if (++frame == 5 || stop) {
                    frame = 0;
                    $scope.$digest();
                }
            };
        };

        $scope.shuffleVirtualNodes = () => {
            $scope.virtualNodes.forEach(node => {
                node.state.position.x = node.state.position.y = node.state.position.z = 0;
            });
            $scope.layoutVirtualNodes();
        };

        $scope.clearVirtualNodes = () => {
            $scope.virtualNodes.slice(0).forEach(node => $scope.removeVirtualNode(node));
        };

        $scope.addVirtualNode = () => {
            $scope.virtualNodes.push(virtualNodeService.build($scope));
            $scope.layoutVirtualNodes();
        };

        $scope.focusVirtualNode = (node) => {
            if ($scope.isFocusedVirtualNode(node)) {
                delete $scope.virtualNodes.focused;
            } else {
                $scope.virtualNodes.focused = node;
            }
        };

        $scope.highlightVirtualNode = (node) => $scope.virtualNodes.highlight = node;

        $scope.isFocusedVirtualNode = (node) => $scope.virtualNodes.focused === node;

        $scope.removeVirtualNode = (node) => {
            node.stop();
            let index = $scope.virtualNodes.indexOf(node);
            $scope.virtualNodes.splice(index, 1);
        };

        $scope.aceLoaded = editorService.configure;

        // Initialize
        $scope.script = initialScript;
        _.times(3, () => $scope.addVirtualNode());
        $scope.testScript();
    });

    angular.bootstrap(angular.element(document), ['app']);
});