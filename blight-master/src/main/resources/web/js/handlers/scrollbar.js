/**
 * Created by nick.caballero on 10/21/15.
 */
define(['jquery', 'knockout', 'scrollbar'], function ($, ko, Ps) {
    ko.bindingHandlers.scrollbar = {
        init: element => {
            Ps.initialize(element);
            $(element).on({
                resize: () => Ps.update(element),
                remove: () => Ps.destroy(element)
            });
        }
    };
});