define(['lodash', 'util', 'knockout'], function (_, util, ko) {
    var api = {};
    api.save = function (pipeline, handlers) {
        var out = [];

        function serializeItem(item) {
            var oi = out.find(_.flow(_.property('item'), util.exactPredicate(item)));
            if (oi) {
                return oi;
            }

            oi = {item: item};
            oi.ui = item.ui;
            var constructor = item.__proto__.constructor;
            oi.name = constructor.name;
            oi.category = (constructor.getCategory || _.constant('util'))();

            var handler = getHandler(handlers, oi);
            if(handler) {
                oi = handler(item, oi);
            }

            out.push(oi);

            var channels = oi.channels = {};

            item.getInputs().forEach((input) => {
                if (input.getInputCount() == 0) {
                    channels[input.getTitle()] = {value: input.toKO()()};
                } else {
                    channels[input.getTitle()] = {
                        inputs: input.getInputs().map((output) => {
                            var item = serializeItem(output.getOwner());
                            return {
                                item: out.findIndex(util.exactPredicate(item)),
                                channel: output.getTitle()
                            }
                        })
                    };
                }
            });

            return oi;
        }

        pipeline.items().forEach(serializeItem);

        out.forEach((item) => {
            delete item.item;
        });

        return JSON.stringify(out);
    };

    function getHandler(handlers, type) {
        return handlers[(type.category + '.' + type.name)];
    }

    api.load = function (pipeline, nodeTypes, data, handlers) {
        try {
            data = JSON.parse(data);
        } catch (e) {
            alert('Encountered error');
            console.error(e);
            return;
        }

        function initialize(item) {
            if (item.instance) {
                return item.instance;
            }

            // Find the item type
            var type = _(nodeTypes).pluck('nodes').map(ko.unwrap).flatten().filter(function (type) {
                return type.category == item.category && type.name == item.name;
            }).first();
            if (!type) {
                throw 'Failed to find type: '+ item.category + ' ' + item.name;
            }

            // Create the new instance
            var instance;
            var typeHandler = getHandler(handlers, type);
            if (typeHandler) {
                instance = typeHandler(item);
            } else {
                instance = new type.type();
            }
            item.instance = instance;

            // Update channel links
            _.forOwn(item.channels, function (ref, name) {
                var input = instance.getInput(name);
                if (ref.value) {
                    input.toKO()(ref.value);
                } else {
                    _.forEach(ref.inputs, function (outputRef) {
                        var outputOwner = initialize(data[outputRef.item]);
                        var output = outputOwner.getOutput(outputRef.channel);
                        input.bindInput(output);
                    });
                }
            });

            instance.ui = item.ui;

            return instance;
        }

        var items = data.map(initialize);
        pipeline.items(items);
    };
    return api;
});