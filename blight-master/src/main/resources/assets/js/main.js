require([
    'jquery',
    'knockout',
    'lodash',
    'util',
    'pipeline/main',
    'pipeline/nodes/util',
    'handlers/qtip',
    'handlers/scrollbar'], function ($, ko, _, util, pipeline, utilNodes) {

    var vm = {};
    vm._ = _;
    vm.boxes = ko.observable({});

    vm.reload = function () {
        $.ajax({
            url: '/node',
            dataType: 'json',
            success: function (data) {
                var boxes = vm.boxes();
                util.merge(data, boxes);
                vm.boxes.valueHasMutated();
            }
        })
    };

    vm.pipeline = new pipeline.Pipeline(vm.boxes);

    vm.addBox = function () {
        var id = _.keys(vm.boxes()).length + 1;
        vm.boxes()[id] = {id: id};
        vm.boxes.valueHasMutated();
    };

    vm.nodeTypes = [];

    _.forOwn(utilNodes, function (v, k) {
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
            nodes: _.sortBy(nodes, 'name')
        };
    }));

    vm.addNodeOfType = function (type) {
        vm.pipeline.addNode('pipeline/nodes/' + type.module, type.init);
    };

    vm.toolboxCollapsed = ko.observable();
    ko.applyBindings(vm);
});