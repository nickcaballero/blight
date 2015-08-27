require.config(
    {
        paths: {
            knockout: 'https://cdnjs.cloudflare.com/ajax/libs/knockout/3.3.0/knockout-min',
            jquery: 'https://cdnjs.cloudflare.com/ajax/libs/jquery/3.0.0-alpha1/jquery.min',
            raphael: 'https://cdnjs.cloudflare.com/ajax/libs/raphael/2.1.4/raphael-min',
            lodash: 'https://cdnjs.cloudflare.com/ajax/libs/lodash.js/3.10.1/lodash.min',
            d3: 'https://cdnjs.cloudflare.com/ajax/libs/d3/3.5.6/d3.min',
            three: 'https://cdnjs.cloudflare.com/ajax/libs/three.js/r71/three.min',
            colorWheel: 'https://cdn.rawgit.com/jweir/colorwheel/b1f61d6dbad207832a53c6eb3b0d0fbbdd69da95/colorwheel',
            canvasjs: 'https://cdnjs.cloudflare.com/ajax/libs/canvasjs/1.7.0/canvasjs.min'
        },
        shim: {
            colorWheel: {
                deps: ['jquery', 'raphael'],
                exports: 'Raphael.colorwheel'
            },
            three: {
                exports: 'THREE'
            }
        }
    }
);