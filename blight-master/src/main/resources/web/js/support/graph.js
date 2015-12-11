/**
 * Created by nick.caballero on 10/20/15.
 */
define([
    'd3',
    'lodash',
    'pipeline/nodes/node',
    'pipeline/channel',
    'text!./templates/graph.html',
    'handlers/chart'
], function (d3, _, node, channel, template) {
    var type = node.Node.subclass('Graph', (prototype, _pof, _pom, _pif) => {
        prototype.init = function () {
            prototype.super.init.call(this, template);
            var streamBuild = o => o.map(v => d3.round(parseFloat(v), 3)).filter(_.negate(isNaN)).distinctUntilChanged();

            var xc = channel.buildObservedStream(streamBuild);
            var yc = channel.buildObservedStream(streamBuild);
            var x = node.addPlainInputChannel(_pof, 'x', this, true, xc).getStream().toKO(false, true);
            var y = node.addPlainInputChannel(_pof, 'y', this, true, yc).getStream().toKO(false, true);

            this.getChartData = () => {
                return {
                    x: x(),
                    y: y()
                };
            };
        };
    });
    type.getHelp = () => 'Graph UI';
    return type;
});