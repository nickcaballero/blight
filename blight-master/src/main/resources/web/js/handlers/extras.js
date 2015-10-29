/**
 * Created by nick.caballero on 10/19/15.
 */
define(['jquery', 'knockout'], function ($, ko) {
    ko.bindingHandlers.animate = {
        init: function (element) {
            $(element).data('animateThrottle', _.throttle(function (start, stop) {
                $(element).stop();
                $(element).css(start);
                $(element).animate(stop, 50);
            }, 75));
        },
        update: function (element, valueAccessor) {
            var value = valueAccessor();
            ko.unwrap(value.trigger);
            var throttled = $(element).data('animateThrottle');
            if (throttled) {
                throttled(value.start, value.stop);
            }
        }
    };
});