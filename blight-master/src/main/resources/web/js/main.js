require([
    'jquery',
    'knockout',
    'lodash',
    'util',
    'rx',
    'pipeline/main',
    'pipeline/storage',
    'pipeline/nodes/util',
    'pipeline/nodes/box',
    'support/main',
    'handlers/qtip',
    'handlers/scrollbar',
    'handlers/jointDiagram',
    'rx-dom'], function ($, ko, _, util, Rx, pipeline, pipelineStorage, utilNodes, boxNode, supportNodes) {

    var socketPrefix = (location.protocol == 'https:' ? 'wss' : 'ws') + '://' + location.host;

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
    populateNodeTypes(supportNodes, 'util');

    vm.nodeTypes = _.values(_.mapValues(_.groupBy(vm.nodeTypes, 'category'), function (nodes, category) {
        return {
            category: category,
            collapsed: ko.observable(true),
            addNode: vm.addNodeOfType,
            visible: _.constant(true),
            nodes: _.sortBy(nodes, 'name')
        };
    }));

    var createBoxNode = (node) => {
        var url = socketPrefix + '/node/socket/' + node.id;
        var openObserver = Rx.Observer.create(() => {
            socket.onNext(util.socketRequest('consume', {
                rate: 50,
                types: ['ATTITUDE']
            }))
        });
        var socket = Rx.DOM.fromWebSocket(url, null, openObserver);
        return new boxNode(node, socket.map((msg) => JSON.parse(msg.data)), socket);
    };

    vm.nodeTypes.push({
        category: 'box',
        collapsed: ko.observable(true),
        visible: (node) => !_.find(vm.pipeline.items(), (item) => item.constructor === boxNode && item.getId() === node.id),
        addNode: (node) => {
            vm.pipeline.addNode(createBoxNode(node));
        },
        nodes: ko.computed(() => _.map(_.values(vm.boxes()), (box) => {
            box = _.assign({}, box);
            box.help = 'Just a box';
            box.category = 'box';
            box.name = boxNode.name;
            return box;
        }))
    });

    function doSave() {
        return pipelineStorage.save(vm.pipeline, {
            'box.BoxNode': function (item, data) {
                data.id = item.getId();
                return data;
            }
        });
    }

    function doLoad(data) {
        var boxReferences = _.values(vm.boxes());

        pipelineStorage.load(vm.pipeline, vm.nodeTypes, data, {
            'box.BoxNode': function (item) {
                if (boxReferences.length == 0) {
                    throw 'No boxes available';
                }

                return createBoxNode(boxReferences.shift());
            }
        });
    }

    function doClear() {
        vm.pipeline.items().slice(0).forEach(item => {
            vm.pipeline.remove(item);
        });
    }

    vm.save = () => {
        localStorage['data'] = doSave();
    };

    vm.load = () => {
        var data = localStorage['data'];
        if (data) {
            doLoad(data);
        }
    };

    vm.copyRig = () => {
        alert(btoa(JSON.stringify(doSave())));
    };

    vm.loadRig = () => {
        if (confirm('Are you sure?')) {
            var data = prompt('Data');
            if (data) {
                data = JSON.parse(atob(data));
                vm.clearRig();
                doLoad(data);
            }
        }
    };

    vm.clearRig = () => {
        if (confirm('Are you sure?')) {
            doClear();
        }
    };

    vm.toolboxCollapsed = ko.observable();
    ko.applyBindings(vm);

    var socket = new WebSocket(socketPrefix + '/master/socket');
    socket.onmessage = function (event) {
        var data = JSON.parse(event.data);
        if (data.state == 'CONNECTED') {
            vm.boxes()[data.node.id] = data.node;
        } else {
            delete vm.boxes()[data.node.id];
        }
        vm.boxes.valueHasMutated();
    };

    $.ajax({
        url: '/node',
        success: function (boxes) {
            boxes.forEach(box => {
                vm.boxes()[box.id] = box;
            });
            vm.boxes.valueHasMutated();
        },
        complete: function () {
            vm.load();
        }
    });

    $(window).bind('beforeunload', function () {
        vm.save();
    });
});