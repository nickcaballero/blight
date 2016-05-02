define(['angular', 'lodash', 'ace'], function (angular, _, ace) {
    var module = angular.module('editorService', []);
    module.factory('editorService', function () {
        return {
            configure: function (editor) {
                editor.renderer.setShowGutter(true);
                editor.renderer.setTheme('ace/theme/twilight');
                editor.session.setMode('ace/mode/javascript');

                editor.setOptions({
                    enableBasicAutocompletion: true
                });

                function handlePrefix(prefix, value) {
                    return prefix ? prefix + '.' + value : value;
                }

                function reduceDocs(api, prefix = '', target = []) {
                    return _.reduce(api, (agg, v, k) => {
                        let fullKey = handlePrefix(prefix, k);
                        if (_.isFunction(v)) {
                            let parameters = angular.injector.$$annotate(v);
                            let placeholders = parameters.map((n, i) => '${' + (i + 1) + ':' + n + '}').join(',');
                            agg.push({
                                caption: fullKey,
                                value: k,
                                meta: 'api.fn',
                                snippet: k + '(' + placeholders + ')',
                                documentation: v(),
                                parameters: parameters,
                                type: 'api'
                            });
                        } else {
                            reduceDocs(v.exports, k, agg);
                        }
                        return agg;
                    }, target);
                }

                var docs = reduceDocs({
                    node: {
                        exports: {
                            led: function (color, value) {
                                return 'Change LED (red, green, blue) between 0 and 100. ' +
                                    'If no value is provided, current value for LED is returned';
                            },
                            listen: function (callback, rate) {
                                return 'Monitor attitude changes at given rate (ms)';
                            }
                        }
                    }
                });

                let lang = ace.require('ace/lib/lang');
                editor.completers.unshift({
                    getCompletions: function (editor, session, pos, prefix, callback) {
                        callback(null, docs);
                    },
                    getDocTooltip: function (item) {
                        if (item.type == 'api' && !item.docHTML) {
                            item.docHTML = [
                                '<b>', lang.escapeHTML(item.caption), '</b>',
                                '<hr />',
                                item.documentation,
                                '<hr />',
                                '<pre>', item.value, '(', item.parameters.join(','), ')', '<pre>'
                            ].join('');
                        }
                    }
                });
            }
        };
    });
    return module;
});