require(['jquery', 'knockout'], function ($, ko) {
    var nodeSocket = ko.observable();
    var vm = {};
    vm.nodes = ko.observableArray();
    vm.types = ko.observableArray();
    vm.rate = ko.observable(1000);
    vm.reload = function () {
        vm.nodes.removeAll();
        $.ajax({
            url: '/node',
            dataType: 'json',
            success: function (data) {
                var nodes = vm.nodes();
                data.forEach(function (node) {
                    node.lastReading = ko.observable();
                    nodes.push(node);
                });
                vm.nodes.valueHasMutated();
            }
        })
    };
    vm.consumeReadings = function (node) {
        var socket = new WebSocket("ws://" + location.host + "/node/socket/" + node.id);
        socket.onmessage = function (event) {
            var reading = JSON.parse(event.data);
            node.lastReading(reading);
        };
        socket.onopen = function () {
            nodeSocket(socket);
        };
    };

    ko.computed(function () {
        var socket = nodeSocket();
        if (socket) {
            var request = {
                rate: vm.rate(),
                types: vm.types()
            };
            socket.send(JSON.stringify(request));
        }
    });

    ko.applyBindings(vm);
});