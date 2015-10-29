/**
 * Created by nick.caballero on 10/17/15.
 */
define(['jquery', 'knockout', 'three', 'd3'], function($, ko, THREE, d3) {

    var rollScale = d3.scale.linear().domain([-90, 90]).range([0, Math.PI]);
    var pitchScale = d3.scale.linear().domain([-180, 180]).range([0, 2 * Math.PI]);
    var yawScale = d3.scale.linear().domain([0, 360]).range([0, 2 * Math.PI]);
    var threeColorScale = d3.scale.linear().domain([0, 100]).range([0, 1]);

    ko.bindingHandlers.cube = {
        update: function (element, valueAccessor, allBindings, viewModel, bindingContext) {
            $(element).html('');

            var data = valueAccessor();
            var scene = new THREE.Scene();
            var camera = new THREE.PerspectiveCamera(50, 1, 1, 10000);

            var renderer = new THREE.WebGLRenderer();
            renderer.setSize(250, 250);
            element.appendChild(renderer.domElement);

            var geometry = new THREE.BoxGeometry(100, 100, 100, 10, 10, 10);
            var material = new THREE.MeshBasicMaterial({color: 0xfffff, wireframe: true});
            var cube = new THREE.Mesh(geometry, material);
            scene.add(cube);
            camera.position.z = 0;
            camera.position.x = -250;
            camera.lookAt(cube.position);

            function render() {
                requestAnimationFrame(render);
                cube.rotation.x = -rollScale(data.roll.peek());
                cube.rotation.y = pitchScale(data.pitch.peek());
                cube.rotation.z = yawScale(data.yaw.peek());
                cube.material.color.r = threeColorScale(data.red.peek());
                cube.material.color.g = threeColorScale(data.green.peek());
                cube.material.color.b = threeColorScale(data.blue.peek());
                renderer.render(scene, camera);
            }

            render();
        }
    };
});