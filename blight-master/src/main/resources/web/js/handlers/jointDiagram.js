/**
 * Created by nick.caballero on 10/17/15.
 */
define([
    'jquery',
    'knockout',
    'lodash',
    'util',
    'joint-core',
    'd3',
    'joint-layout',
    'joint-devs',
    './extras'], function ($, ko, _, util, joint) {

    "use strict";

    joint.shapes.html = {};
    joint.shapes.html.Element = joint.shapes.devs.Model.extend({
        portMarkup: '<g class="port port<%= id %>"><rect class="port-body"/></g>',
        markup: '<g class="rotatable"><g class="scalable"><rect class="body"/></g><g class="inPorts"/><g class="outPorts"/></g>',
        defaults: joint.util.deepSupplement({
            type: 'html.Element',
            attrs: {
                '.': {magnet: false},
                '.port-body': {
                    width: 5,
                    height: 24,
                    magnet: true,
                    stroke: 'none'
                },
                '.body': {
                    stroke: 'none',
                    'fill-opacity': 0
                },
                '.inPorts rect': {fill: '#16A085', magnet: 'passive', type: 'input'},
                '.outPorts rect': {fill: '#E74C3C', type: 'output'}
            }
        }, joint.shapes.devs.Model.prototype.defaults),

        getPortAttrs: function (portName, i, total, selector, type) {
            var attrs = {};

            var portClass = 'port' + i;
            var portSelector = selector + '>.' + portClass;
            var portLabelSelector = portSelector + '>.port-label';
            var portBodySelector = portSelector + '>.port-body';

            var margin = 5;
            var header = 25;
            var border = 1;
            var width = this.get('attrs')['.port-body'].width;
            var height = this.get('attrs')['.port-body'].height;
            var x = selector == '.outPorts' ? this.get('size').width - margin : -width + margin;
            var y = (height * i) + header + margin + border + (border * i);

            attrs[portLabelSelector] = {text: portName};
            attrs[portBodySelector] = {port: {id: portName || _.uniqueId(type), type: type}};
            attrs[portSelector] = {transform: 'translate(' + x + ', ' + y + ')'};
            return attrs;
        }
    });

    joint.shapes.html.ElementView = joint.dia.ElementView.extend(_.assign({}, joint.shapes.basic.PortsViewInterface, {
        template: '<div class="html-element"></div>',
        initialize: function () {
            var self = this;
            _.bindAll(this, 'updateBox');
            joint.dia.ElementView.prototype.initialize.apply(self, arguments);

            var $box = self.$box = $(self.template);
            $box.html(self.model.get('template'));
            ko.applyBindings({
                item: self.model.get('item'),
                model: self.model,
                toFront: function () {
                    self.model.toFront();
                    $box.detach();
                    self.paper.$el.find('svg').before($box);
                },
                remove: function () {
                    var item = self.model.get('item');
                    self.paper.$el.closest('.joint-diagram-container').data('joint').config().remove(item)
                }
            }, $box[0]);

            self.model.on('change', self.updateBox, self);
            self.model.on('remove', self.removeBox, self);
        },
        render: function () {
            var self = this;
            var $box = self.$box;

            $box.resize(function () {
                self.model.resize($box.outerWidth(), $box.outerHeight());
                self.model.updatePortsAttrs();
                joint.dia.ElementView.prototype.render.apply(self, arguments);
            });

            self.paper.$el.prepend($box);
            self.updateBox();
            $box.trigger('resize');
            return self;
        },
        updateBox: function () {
            var bbox = this.model.getBBox();
            this.$box.css({
                left: bbox.x,
                top: bbox.y,
                transform: 'rotate(' + (this.model.get('angle') || 0) + 'deg)'
            });
        },
        removeBox: function () {
            this.$box.remove();
            ko.cleanNode(this.$box[0]);
        }
    }));

    function mapMatcher(values, map) {
        return _.filter(_.map(values, function (si) {
            return _.findKey(map, util.exactPredicate(si));
        }));
    }

    var colorScale = d3.scale.category10().domain([0, 9]);

    ko.bindingHandlers.jointDiagram = {
        init: function (element, valueAccessor, allBindings, viewModel, bindingContext) {
            var config = valueAccessor();

            var $element = $(element);
            var graph = new joint.dia.Graph;
            var paper = new joint.dia.Paper({
                el: $element,
                model: graph,
                gridSize: 1,
                defaultLink: new joint.dia.Link({
                    attrs: {'.marker-target': {d: 'M 10 0 L 0 5 L 10 10 z'}}
                }),
                validateConnection: function (cellViewS, magnetS, cellViewT, magnetT, end, linkView) {
                    if (magnetS && magnetS.getAttribute('type') === 'input') {
                        return false;
                    } else if (cellViewS === cellViewT) {
                        return false;
                    } else if (!magnetT || magnetT.getAttribute('type') !== 'input') {
                        return false;
                    } else {
                        return config.acceptLink(
                            magnetS.getAttribute('port'),
                            cellViewS.model.get('item'),
                            magnetT.getAttribute('port'),
                            cellViewT.model.get('item'));
                    }
                },
                snapLinks: {radius: 25}
            });

            $element.data('joint', {
                graph: graph,
                paper: paper,
                config: valueAccessor
            }).addClass('joint-diagram-container');

            var resize = () =>
                paper.setDimensions($element.innerWidth(), $element.innerHeight());
            $(window).resize(resize);
            resize();

            var itemMap = {}, elementMap = {};
            var reloading = false;

            function getOwnerByLinkBind(bind) {
                return bind && bind.id && itemMap[bind.id];
            }

            function getInputByLinkBind(bind) {
                var node = getOwnerByLinkBind(bind);
                return node && config.inputLinkRef(node, bind.port);
            }

            function getOutputByLinkBind(bind) {
                var node = getOwnerByLinkBind(bind);
                return node && config.outputLinkRef(node, bind.port);
            }

            function channelLink(previousSource, newSource, previousTarget, newTarget) {
                newSource = getOutputByLinkBind(newSource);
                newTarget = getInputByLinkBind(newTarget);
                previousSource = getOutputByLinkBind(previousSource);
                previousTarget = getInputByLinkBind(previousTarget);

                if (previousSource && previousTarget) {
                    config.unlink(previousTarget, previousSource);
                }

                if (newSource && newTarget) {
                    config.link(newTarget, newSource);
                }
            }

            function isLinkLinked(cell) {
                return getOutputByLinkBind(cell.get('source')) && getInputByLinkBind(cell.get('target'));
            }

            function updateLinkColor(cell) {
                var bind = cell.get('target');
                var item = getOwnerByLinkBind(bind);
                var linkColor = '#ccc';

                if (item) {
                    var id = _.findKey(itemMap, util.exactPredicate(item));
                    var element = elementMap[id];
                    if (element) {
                        var interpolator = element.get('linkInterpolator');

                        var links = graph.getConnectedLinks(element, {
                            inbound: true
                        });
                        var index = links.indexOf(cell);
                        linkColor = interpolator(d3.scale.linear().domain([0, 3]).range([0, 1])(index % 3));
                    }
                }

                cell.attr({
                    '.connection': {stroke: linkColor},
                    '.marker-target': {fill: linkColor, stroke: linkColor}
                });
            }

            function configureLink(link) {

                link.set('connector', {name: 'rounded'});
                link.set('router', {
                    name: 'metro',
                    args: {
                        steps: 4,
                        startDirections: ['left', 'right'],
                        endDirections: ['left', 'right']
                    }
                });

                var moving = false, changes = [];

                function makeLinkChange() {
                    if (!moving) {
                        changes.unshift(arguments);
                        _.forEach(changes, function (change) {
                            channelLink.apply(this, change);
                        });
                        changes = [];
                    } else {
                        changes[changes.length] = arguments;
                    }
                }

                link.on('change:z', function (cell) {
                    moving = !moving;
                    makeLinkChange();
                    updateLinkColor(cell);
                });

                link.on('change:source', function (cell) {
                    makeLinkChange(cell.previous('source'), cell.get('source'), cell.get('target'), cell.get('target'));
                });

                link.on('change:target', function (cell) {
                    makeLinkChange(cell.get('source'), cell.get('source'), cell.previous('target'), cell.get('target'));
                });

                updateLinkColor(link);

                return link;
            }

            config.items.subscribe(function (data) {
                reloading = true;

                var previousPositions = graph.getElements().map(element => {
                    return {
                        position: element.get('position'),
                        item: element.get('item')
                    };
                });

                graph.clear();
                itemMap = {};
                elementMap = {};

                let repositionElements = [];

                var elements = data.map(function (item, i) {
                    var position = _.find(previousPositions, _.flow(_.property('item'), util.exactPredicate(item)));
                    position = _.get(position, 'position');
                    if (position && position.generated) {
                        position = undefined;
                    }

                    var element = new joint.shapes.html.Element({
                        item: item,
                        template: config.template(item),
                        position: position,
                        size: config.size(item)(),
                        inPorts: config.inPorts(item),
                        outPorts: config.outPorts(item),
                        linkInterpolator: d3.interpolate(colorScale(i % 10), 'white')
                    });

                    if (!position) {
                        repositionElements.push(element);
                    }

                    itemMap[element.id] = item;
                    elementMap[element.id] = element;
                    return element;
                });

                var links = [];
                _.forEach(data, function (item) {
                    var id = _.findKey(itemMap, util.exactPredicate(item));
                    links.push.apply(links, _.flatten(_.map(config.incomingLinks(item), (inputs, port) => {
                        var target = {id: id, port: port};
                        return inputs.map(input => {
                            var elements = mapMatcher([input.item], itemMap);
                            return elements.length && configureLink(new joint.dia.Link({
                                    source: {
                                        id: elements[0],
                                        port: input.port
                                    },
                                    target: target
                                }));
                        }).filter(_.identity);
                    })));
                });

                graph.addCells([].concat(elements, links));

                _.defer(() => {
                    let margin = config.initialMargin;
                    let biggestW = 0;
                    let currentX = margin + config.initialX;
                    let currentY = margin;
                    repositionElements.forEach(element => {
                        var size = element.get('size');
                        biggestW = Math.max(size.width, biggestW);
                        var position = {
                            x: currentX,
                            y: currentY,
                            initial: true,
                            generated: true
                        };
                        currentY += size.height + margin;
                        var paperSize = {
                            width: $element.innerWidth(),
                            height: $element.innerHeight()
                        };
                        if (currentY + 50 > paperSize.height) {
                            currentY = margin;
                            currentX += size.width + margin;
                        }
                        if (currentX + 50 > paperSize.width) {
                            currentX = margin;
                        }
                        element.set('position', position);
                    });
                });

                //joint.layout.DirectedGraph.layout(graph, {setLinkVertices: false, marginX: 10, marginY: 10});
                reloading = false;
            });

            graph.on('add', cell => {
                if (reloading) {
                    return;
                }
                if (cell.get('type') == 'link') {
                    configureLink(cell);
                }
            });

            graph.on('remove', cell => {
                if (reloading) {
                    return;
                }
                if (cell.get('type') == 'link') {
                    channelLink(cell.get('source'), null, cell.get('target'));
                }
            });

            var updateCollisions = _.debounce(cell => {
                graph.getLinks().forEach(link => {
                    if (cell !== link) {
                        paper.findViewByModel(link).update();
                    }
                });
            }, 200);

            graph.on('change:position', (cell) => {
                updateCollisions(cell);
                if (!cell.isLink()) {
                    var position = cell.get('position');
                    delete position[position.initial ? 'initial' : 'generated'];
                }
            });
        }
    };
});