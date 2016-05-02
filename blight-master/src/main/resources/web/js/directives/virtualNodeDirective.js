define(['angular', 'three', 'd3', 'lodash',
    'three/controls/orbit', 'three/modifiers/subdivision'], function (angular, THREE, d3, _) {
    var module = angular.module('virtualNodeDirective', []);

    let vertexShader = `
uniform vec3 viewVector;
uniform float c;
uniform float p;
varying float intensity;
void main()
{
    vec3 vNormal = normalize( normalMatrix * normal );
	vec3 vNormel = normalize( normalMatrix * viewVector );
	intensity = pow( c - dot(vNormal, vNormel), p );

    gl_Position = projectionMatrix * modelViewMatrix * vec4( position, 1.0 );
}`;

    let fragmentShader = `
uniform vec3 glowColor;
varying float intensity;
void main()
{
	vec3 glow = glowColor * intensity;
    gl_FragColor = vec4( glow, 1.0 );
}`;

    module.directive('virtualNode', function () {

        const roomSize = 5;
        const cubeSize = .3;
        const colorScale = d3.scale.linear().domain([0, 100]).range([0, 1]);
        const positionScale = v => v * .1;
        positionScale.invert = v => v * 10;

        function makePlane(material, scene, size) {
            let geometry = new THREE.PlaneGeometry(size, size);
            let mesh = new THREE.Mesh(geometry, material);
            mesh.receiveShadow = true;
            mesh.castShadow = true;
            scene.add(mesh);
            return mesh;
        }

        function buildRoom(scene, size) {
            let halfSize = size / 2;
            let roomMaterial = new THREE.MeshStandardMaterial({
                roughness: 0.8,
                color: 0xffffff,
                metalness: 0.2,
                bumpScale: 0.0005
            });

            let floor = makePlane(roomMaterial, scene, size);
            floor.geometry.applyMatrix(new THREE.Matrix4().makeRotationX(-Math.PI / 2));
            floor.position.setY(-halfSize);

            let ceiling = makePlane(roomMaterial, scene, size);
            ceiling.geometry.applyMatrix(new THREE.Matrix4().makeRotationX(Math.PI / 2));
            ceiling.position.setY(halfSize);

            let north = makePlane(roomMaterial, scene, size);
            north.position.setZ(-halfSize);
            // north.position.setY(halfSize);

            let south = makePlane(roomMaterial, scene, size);
            south.geometry.applyMatrix(new THREE.Matrix4().makeRotationX(Math.PI));
            south.position.setZ(halfSize);
            // south.position.setY(halfSize);

            let east = makePlane(roomMaterial, scene, size);
            east.geometry.applyMatrix(new THREE.Matrix4().makeRotationY(Math.PI / 2));
            east.position.setX(-halfSize);
            // east.position.setY(halfSize);

            let west = makePlane(roomMaterial, scene, size);
            west.geometry.applyMatrix(new THREE.Matrix4().makeRotationY(-Math.PI / 2));
            west.position.setX(halfSize);
            // west.position.setY(halfSize);
        }

        function cameraSize(type, scope, element) {
            let size = scope[type];
            return size == 'auto' ? element.parent()[type]() : size;
        }

        function buildBox(node, scene, camera) {
            let color = new THREE.Color(0x000000);
            let lighterColor = color.clone();

            let glowMaterial = new THREE.ShaderMaterial({
                uniforms: {
                    "c": {type: "f", value: 1},
                    "p": {type: "f", value: 1},
                    glowColor: {type: "c", value: lighterColor},
                    viewVector: {type: "v3", value: camera.position}
                },
                vertexShader: vertexShader,
                fragmentShader: fragmentShader,
                side: THREE.FrontSide,
                blending: THREE.AdditiveBlending,
                transparent: false
            });

            let geometry = new THREE.CubeGeometry(cubeSize, cubeSize, cubeSize, 2, 2, 2);
            let smoothModifier = new THREE.SubdivisionModifier(3);
            smoothModifier.modify(geometry);
            let cube = new THREE.Mesh(geometry, glowMaterial);
            cube.castShadow = true;
            cube.receiveShadow = true;
            scene.add(cube);

            let light = new THREE.PointLight(color.getHex(), 1, 100, 3);
            light.castShadow = true;
            light.shadow.mapSize.width = 1024;
            light.shadow.mapSize.height = 1024;
            light.shadow.bias = 0.0001;
            light.color = color;
            light.power = 800;
            light.position = cube.position.clone();
            scene.add(light);

            let lightHelper = new THREE.PointLightHelper(light, cubeSize * 2);

            let wasHighlighted = false;
            return {
                update: (focused, highlight) => {
                    let ledState = node.state.led;
                    let position = node.state.position;

                    color.setRGB(
                        colorScale(ledState.red),
                        colorScale(ledState.green),
                        colorScale(ledState.blue));
                    lighterColor.setStyle(d3.rgb(color.getStyle()).brighter(3).toString());

                    if (!focused) {
                        cube.position.set(
                            positionScale(position.x),
                            positionScale(position.y),
                            positionScale(position.z));
                    } else {
                        position.x = positionScale.invert(cube.position.x);
                        position.y = positionScale.invert(cube.position.y);
                        position.z = positionScale.invert(cube.position.z);
                    }

                    highlight = highlight || focused;
                    if (highlight && !wasHighlighted) {
                        scene.add(lightHelper);
                    } else if (!highlight && wasHighlighted) {
                        scene.remove(lightHelper);
                    }
                    wasHighlighted = highlight;

                    light.position.set(
                        cube.position.x,
                        cube.position.y,
                        cube.position.z);

                    // Align glow
                    glowMaterial.uniforms.viewVector.value = new THREE.Vector3().subVectors(camera.position, cube.position);
                },
                destroy: () => {
                    scene.remove(cube);
                    scene.remove(light);
                },
                position: () => cube.position,
                node: node
            };
        }

        function link(scope, element) {
            let cubes = [];

            let camera = new THREE.PerspectiveCamera(70);
            camera.near = cubeSize;
            camera.far = 5000;
            camera.position.z = 2;
            camera.position.y = 2;
            camera.position.x = 2;

            let scene = new THREE.Scene();

            buildRoom(scene, roomSize);

            let renderer = new THREE.WebGLRenderer({
                antialias: true
            });
            renderer.shadowMap.enabled = true;
            renderer.shadowMap.type = THREE.PCFSoftShadowMap;
            renderer.toneMapping = THREE.ReinhardToneMapping;
            renderer.physicallyCorrectLights = true;
            renderer.setPixelRatio(window.devicePixelRatio);
            renderer.setClearColor(0x000000);
            element.append(renderer.domElement);

            let controls = new THREE.OrbitControls(camera, renderer.domElement);
            controls.target = new THREE.Vector3(0, 0, 0);
            controls.enableDamping = true;
            controls.enableZoom = true;
            controls.enablePan = true;
            controls.dampingFactor = 0.25;
            controls.minDistance = cubeSize * 2;
            controls.maxDistance = roomSize * 2;

            let throttledDigest = ((fn) => _.throttle(() => scope.$apply(fn), 100))((() => {
            }));

            function animate() {
                // Update size
                let width = cameraSize('width', scope, element);
                let height = cameraSize('height', scope, element);
                camera.aspect = width / height;
                camera.updateProjectionMatrix();
                renderer.setSize(width, height);

                // Update UI
                if (scope.focusedNode) {
                    let node = cubes.find(c => c.node === scope.focusedNode);
                    let position = node && node.position();
                    if (position) {
                        controls.target = position;
                    }
                } else {
                    controls.target = controls.target.clone();
                }
                controls.update();

                // External animation
                if (scope.animate) {
                    scope.animate();
                }

                // Update cubes
                cubes.forEach(c => {
                    let focused = scope.focusedNode === c.node;
                    c.update(focused, scope.highlightNode === c.node);
                    if (focused) {
                        throttledDigest();
                    }
                });

                // Finally render
                renderer.render(scene, camera);
            }

            var animationLoop = function () {
                animate();
                requestAnimationFrame(animationLoop);
            };
            animationLoop();

            scope.$watchCollection('nodes', function (data, oldData) {
                let removed = _.differenceBy(oldData, data);
                _.remove(cubes, c => _.includes(removed, c.node)).forEach(c => c.destroy());

                let added = !cubes.length ? data : _.differenceBy(data, oldData);
                cubes = cubes.concat(added.map(node => buildBox(node, scene, camera)));
            });
        }

        return {
            restrict: 'E',
            scope: {
                nodes: '=',
                animate: '=',
                focusedNode: '=',
                highlightNode: '=',
                width: '=',
                height: '='
            },
            link: link
        };
    });

    return module;
});