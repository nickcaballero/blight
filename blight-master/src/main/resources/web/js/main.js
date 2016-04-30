require(['jquery'], function ($) {
    var boxes = {};

    var socketPrefix = (location.protocol == 'https:' ? 'wss' : 'ws') + '://' + location.host;
    var masterSocket = new WebSocket(socketPrefix + '/master/socket');
    setupRpc(masterSocket, function (data) {
        const id = data.node.id;
        if (data.state == 'CONNECTED') {
            boxes[id] = new WebSocket(socketPrefix + '/node/socket/' + id);
            setupRpc(boxes[id]);
        } else {
            delete boxes[id];
        }
    });

    $(function () {
        $('#boxScript').change(function () {
            var script = $(this).val();

            rpc(masterSocket, 'latch/create', null, function (latch) {
                $.each(boxes, function (id, socket) {
                    send(socket, 'script', {
                        script: script,
                        latch: latch
                    });
                });

                setTimeout(function () {
                    send(masterSocket, 'latch/release', latch);
                }, 2000);
            });
        });
    });

    function setupRpc(socket, callback) {
        socket.rpcCallbacks = {};
        socket.onmessage = function (event) {
            var data = JSON.parse(event.data);
            let callbacks = socket.rpcCallbacks;
            if (data.id && callbacks[data.id]) {
                let fn = callbacks[data.id];
                delete callbacks[data.id];
                fn(data.payload);
            } else {
                callback && callback(data);
            }
        };
    }

    function rpc(socket, method, payload, callback) {
        let id = Math.random().toString(36).substring(7, 12);
        send(socket, method, {
            id: id,
            payload: payload
        });
        socket.rpcCallbacks[id] = callback;
    }

    function send(socket, method, payload) {
        return socket.send(method + '|' + JSON.stringify(payload));
    }
});