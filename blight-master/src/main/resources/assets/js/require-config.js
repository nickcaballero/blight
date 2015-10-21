require.config(
    {
        baseUrl: 'js',
        paths: {
            knockout: 'https://cdnjs.cloudflare.com/ajax/libs/knockout/3.3.0/knockout-min',
            jquery: 'https://cdnjs.cloudflare.com/ajax/libs/jquery/2.0.3/jquery.min',
            qtip: 'https://cdnjs.cloudflare.com/ajax/libs/qtip2/2.2.1/jquery.qtip.min',
            scrollbar: 'https://cdnjs.cloudflare.com/ajax/libs/jquery.perfect-scrollbar/0.6.7/js/min/perfect-scrollbar.min',
            raphael: 'https://cdnjs.cloudflare.com/ajax/libs/raphael/2.1.4/raphael-min',
            lodash: 'https://cdnjs.cloudflare.com/ajax/libs/lodash.js/3.10.1/lodash.min',
            underscore: 'https://cdnjs.cloudflare.com/ajax/libs/underscore.js/1.8.3/underscore-min',
            d3: 'https://cdnjs.cloudflare.com/ajax/libs/d3/3.5.6/d3.min',
            three: 'https://cdnjs.cloudflare.com/ajax/libs/three.js/r71/three.min',
            colorWheel: 'https://cdn.rawgit.com/jweir/colorwheel/b1f61d6dbad207832a53c6eb3b0d0fbbdd69da95/colorwheel',
            canvasjs: 'https://cdnjs.cloudflare.com/ajax/libs/canvasjs/1.7.0/canvasjs.min',
            mozart: 'https://cdn.rawgit.com/philipwalton/mozart/0.1.0/mozart',

            rx: 'https://cdnjs.cloudflare.com/ajax/libs/rxjs/4.0.6/rx',
            'rx-time': 'https://cdnjs.cloudflare.com/ajax/libs/rxjs/4.0.6/rx.time.min',
            'rx-aggregate': 'https://cdnjs.cloudflare.com/ajax/libs/rxjs/4.0.6/rx.aggregates.min',

            backbone: 'https://cdnjs.cloudflare.com/ajax/libs/backbone.js/1.2.1/backbone-min',
            graphlib: 'https://cdn.rawgit.com/cpettitt/graphlib/v1.0.7/dist/graphlib.core',
            dagre: 'https://cdn.rawgit.com/cpettitt/dagre/v0.7.4/dist/dagre.min',

            'joint-core': 'https://cdn.rawgit.com/clientIO/joint/v0.9.5/dist/joint.core',
            'joint-layout': 'https://cdn.rawgit.com/clientIO/joint/v0.9.5/dist/joint.layout.DirectedGraph.min',
            'joint-devs': 'https://cdn.rawgit.com/clientIO/joint/master/dist/joint.shapes.devs.min',

            text: 'https://cdnjs.cloudflare.com/ajax/libs/require-text/2.0.12/text.min'
        },
        shim: {
            colorWheel: {
                deps: ['jquery', 'raphael'],
                exports: 'Raphael.colorwheel'
            },
            three: {
                exports: 'THREE'
            },
            'joint-layout': {
                deps: ['joint', 'dagre', 'graphlib'],
                exports: 'joint.layout.DirectedGraph',
                init: function (joint, dagre) {
                    window.dagre = dagre;
                }
            },
            'joint-devs': {
                deps: ['joint'],
                exports: 'joint.shapes.devs'
            }
        }
    }
);