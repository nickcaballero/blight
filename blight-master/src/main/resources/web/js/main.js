require([
    'jquery',
    'knockout',
    'lodash',
    'util',
    'rx',
    'pipeline/main',
    'pipeline/nodes/util',
    'pipeline/nodes/box',
    'handlers/qtip',
    'handlers/scrollbar',
    'handlers/jointDiagram',
    'rx-dom'], function ($, ko, _, util, Rx, pipeline, utilNodes, boxNode) {

    var vm = {};
    vm._ = _;
    vm.boxes = ko.observable({});

    vm.pipeline = new pipeline.Pipeline();
    vm.addNodeOfType = function (type) {
        vm.pipeline.addNode('pipeline/nodes/' + type.module, type.init);
    };

    vm.nodeTypes = [];

    _.forOwn(utilNodes, (v, k) => {
        vm.nodeTypes.push({
            module: 'util',
            init: k,
            help: v.getHelp(),
            type: (v.getCategory || _.constant('util'))(),
            name: _.capitalize(k)
        });
    });

    vm.nodeTypes = _.values(_.mapValues(_.groupBy(vm.nodeTypes, 'type'), function (nodes, name) {
        return {
            type: name,
            collapsed: ko.observable(true),
            addNode: vm.addNodeOfType,
            visible: _.constant(true),
            nodes: _.sortBy(nodes, 'name')
        };
    }));

    vm.nodeTypes.push({
        type: 'box',
        collapsed: ko.observable(true),
        visible: (node) => _.find(pipeline.items(), (item) => item.getId() === node.id),
        addNode: (node) => {
            var socket = Rx.DOM.fromWebSocket('ws://' + location.host + '/node/socket/' + node.id, null, Rx.Observer.create(() => {
                socket.onNext(util.socketRequest('consume', {
                    rate: 50,
                    types: ['ATTITUDE']
                }))
            }));
            vm.pipeline.addNode(new boxNode(node, socket.map((msg) => JSON.parse(msg.data)), socket));
        },
        nodes: ko.computed(() => _.map(_.values(vm.boxes()), (box) => {
            box = _.assign({}, box);
            box.help = 'Just a box';
            return box;
        }))
    });

    vm.toolboxCollapsed = ko.observable();
    ko.applyBindings(vm);

    var socket = new WebSocket('ws://' + location.host + '/master/socket');
    socket.onmessage = function (event) {
        var data = JSON.parse(event.data);
        if (data.state == 'CONNECTED') {
            vm.boxes()[data.node.id] = data.node;
        } else {
            delete vm.boxes()[data.node.id];
        }
        vm.boxes.valueHasMutated();
    };
    socket.onopen = function () {
        socket.send(util.socketRequest('nodes'));
    };
});