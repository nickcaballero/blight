require.config({
    baseUrl: 'js',
    paths: {
        jquery: 'https://cdnjs.cloudflare.com/ajax/libs/jquery/2.2.3/jquery.min',
        qtip: 'https://cdnjs.cloudflare.com/ajax/libs/qtip2/2.2.1/jquery.qtip.min',
        scrollbar: 'https://cdnjs.cloudflare.com/ajax/libs/jquery.perfect-scrollbar/0.6.7/js/min/perfect-scrollbar.min',
        raphael: 'https://cdnjs.cloudflare.com/ajax/libs/raphael/2.1.4/raphael-min',
        three: 'https://cdnjs.cloudflare.com/ajax/libs/three.js/r76/three.min',
        'three/controls/orbit': 'https://cdn.rawgit.com/mrdoob/three.js/r76/examples/js/controls/OrbitControls',
        'three/modifiers/subdivision': 'https://cdn.rawgit.com/mrdoob/three.js/r76/examples/js/modifiers/SubdivisionModifier',
        cola: 'http://marvl.infotech.monash.edu/webcola/cola.min',
        colorWheel: 'https://cdn.rawgit.com/jweir/colorwheel/b1f61d6dbad207832a53c6eb3b0d0fbbdd69da95/colorwheel',
        text: 'https://cdnjs.cloudflare.com/ajax/libs/require-text/2.0.12/text.min',
        lodash: 'https://cdnjs.cloudflare.com/ajax/libs/lodash.js/4.11.2/lodash.min',
        d3: 'https://cdnjs.cloudflare.com/ajax/libs/d3/3.5.6/d3.min',
        'angular-core': 'https://cdnjs.cloudflare.com/ajax/libs/angular.js/1.5.5/angular.min',
        'angular-resource': 'https://cdnjs.cloudflare.com/ajax/libs/angular.js/1.5.5/angular-resource.min',
        'angular-ace': 'https://cdn.rawgit.com/angular-ui/ui-ace/v0.2.3/ui-ace.min',
        ace: 'https://cdn.rawgit.com/ajaxorg/ace-builds/v1.2.3/src-min-noconflict/ace',
        'ace-tools': 'https://cdn.rawgit.com/ajaxorg/ace-builds/v1.2.3/src-min-noconflict/ext-language_tools'
    },
    shim: {
        colorWheel: {
            deps: ['jquery', 'raphael'],
            exports: 'Raphael.colorwheel'
        },
        three: {
            exports: 'THREE'
        },
        'three/controls/orbit': {
            deps: ['three'],
            exports: 'THREE.OrbitControls'
        },
        'three/modifiers/subdivision': {
            deps: ['three'],
            exports: 'THREE.SubdivisionModifier'
        },
        'angular-core': {
            exports: "angular"
        },
        'angular-resource': {
            deps: ['angular-core'],
            exports: 'angular'
        },
        'angular-ace': {
            deps: ['angular', 'ace', 'ace-tools'],
            exports: 'angular'
        },
        'ace': {
            exports: 'ace'
        },
        'ace-tools': {
            deps: ['ace'],
            exports: 'ace'
        },
        cola: {
            exports: 'cola'
        }
    }
});