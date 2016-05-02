define(['angular'], function (angular) {

    // Get promise API from Angular
    var $q = null;
    angular.injector(['ng']).invoke(['$q', function (q) {
        $q = q;
    }]);

    /**
     * @constructor
     */
    function RpcCallHandler() {
        this.handlers = {
            then: [],
            error: [],
            finally: []
        };
        this.rpcCallbacks = {};
    }

    RpcCallHandler.prototype.handle = function (event) {
        var data;
        try {
            data = JSON.parse(event.data);
            if (data.id && this.rpcCallbacks[data.id]) {
                let fn = this.rpcCallbacks[data.id];
                delete this.rpcCallbacks[data.id];
                fn(data.payload);
            } else {
                this.handlers.then.forEach(fn => fn(data));
            }
        } catch (e) {
            this.handlers.error.forEach(fn => fn(e, event));
        } finally {
            this.handlers.finally.forEach(fn => fn(data, event));
        }
    };

    /**
     * Register a callback for messages that are not handled by RPC
     * 
     * @param fn
     */
    RpcCallHandler.prototype.then = function (fn) {
        this.handlers.then.push(fn);
    };
    RpcCallHandler.prototype.error = function (fn) {
        this.handlers.error.push(fn);
    };
    RpcCallHandler.prototype.finally = function (fn) {
        this.handlers.finally.push(fn);
    };

    /**
     * Register a handler for RPC ID. Returns a promise that will expire in the time given
     *
     * @param id
     * @param timeout
     * @return {*}
     */
    RpcCallHandler.prototype.register = function (id, timeout) {
        let deferred = $q.defer();
        let timeoutId = setTimeout(() => deferred.reject('timeout'), timeout);
        this.rpcCallbacks[id] = data => {
            clearTimeout(timeoutId);
            deferred.resolve(data);
        };

        return deferred.promise.finally(() => delete this.rpcCallbacks[id]);
    };

    /**
     * Call web socket with method and payload
     *
     * @param method
     * @param payload
     */
    WebSocket.prototype.call = function (method, payload) {
        return this.send(method + '|' + JSON.stringify(payload));
    };

    /**
     * Make RPC call
     *
     * @param {String} method
     * @param {Object} [payload]
     * @param {number} [timeout]
     */
    WebSocket.prototype.rpcCall = function (method, payload, timeout) {
        timeout = timeout || 5000;
        let id = Math.random().toString(36).substring(7, 12);

        this.call(this, method, {
            id: id,
            payload: payload
        });

        return this.rpcSetup().register(id, timeout);
    };

    /**
     * Configure RPC
     *
     * @return {RpcCallHandler}
     */
    WebSocket.prototype.rpcSetup = function () {
        if (this.rpcCallHandler == null) {
            this.rpcCallHandler = new RpcCallHandler();
            this.onmessage = this.rpcCallHandler.handle.bind(this.rpcCallHandler);
        }
        return this.rpcCallHandler;
    };
});