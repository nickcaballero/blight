/**
 * Created by nick.caballero on 10/19/15.
 */
define([
    'jquery',
    'knockout',
    'lodash',
    'qtip'], function ($, ko, _, d3) {

    ko.bindingHandlers.qtip = {
        init: function (element, valueAccessor, allBindings, viewModel) {
            var template = $(document).find(valueAccessor().template).html();
            $(element).qtip({
                content: {
                    text: function(event, api) {
                        _.defer(function() {
                            var content = api.elements.content.get(0);
                            ko.cleanNode(content);
                            $(content).html(template);
                            ko.applyBindings(viewModel, content);
                        });
                        return 'Loading...';
                    }
                }
            });
        }
    };
});