require([
    'jquery',
    'knockout',
    'lodash',
    'util',
    'rx',
    'pipeline/main',
    'pipeline/nodes/util',
    'pipeline/nodes/box',
    'support/main',
    'handlers/qtip',
    'handlers/scrollbar',
    'handlers/jointDiagram',
    'rx-dom'], function ($, ko, _, util, Rx, pipeline, utilNodes, boxNode, supportNodes) {

    var vm = {};
    vm._ = _;
    vm.boxes = ko.observable({});

    vm.pipeline = new pipeline.Pipeline();
    vm.addNodeOfType = function (type) {
        vm.pipeline.addNode(new type.type());
    };

    vm.nodeTypes = [];

    function populateNodeTypes(nodes, type) {
        _.forOwn(nodes, (v, k) => {
            vm.nodeTypes.push({
                init: k,
                type: v,
                help: v.getHelp(),
                category: (v.getCategory || _.constant(type))(),
                name: _.capitalize(k)
            });
        });
    }

    populateNodeTypes(utilNodes, 'util');
    populateNodeTypes(supportNodes, 'support');

    vm.nodeTypes = _.values(_.mapValues(_.groupBy(vm.nodeTypes, 'category'), function (nodes, category) {
        return {
            category: category,
            collapsed: ko.observable(true),
            addNode: vm.addNodeOfType,
            visible: _.constant(true),
            nodes: _.sortBy(nodes, 'name')
        };
    }));

    vm.nodeTypes.push({
        category: 'box',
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