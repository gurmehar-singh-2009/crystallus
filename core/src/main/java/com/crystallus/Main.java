package com.crystallus;

import com.badlogic.gdx.ApplicationListener;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.InputAdapter;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.Batch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.maps.tiled.TiledMap;
import com.badlogic.gdx.maps.tiled.TiledMapTileLayer;
import com.badlogic.gdx.maps.tiled.TmxMapLoader;
import com.badlogic.gdx.maps.tiled.renderers.OrthogonalTiledMapRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.physics.box2d.*;
import com.badlogic.gdx.utils.ScreenUtils;
import com.badlogic.gdx.utils.viewport.FitViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.crystallus.entity.Player;

public class Main extends InputAdapter implements ApplicationListener {
    private World world;
    private OrthographicCamera camera;
    private Viewport viewport;
    private Player player;

    private TiledMap map;
    private OrthogonalTiledMapRenderer mapRenderer;

    private Animation<TextureRegion> stand;

    private Box2DDebugRenderer debugRenderer;

    @Override
    public void create() {
        Box2D.init();
        debugRenderer = new Box2DDebugRenderer();

        world = new World(new Vector2(0f, -60f), true);
        camera = new OrthographicCamera();
        viewport = new FitViewport(16f * 2.5f, 9f * 2.5f, camera);

        player = new Player(world);

        map = new TmxMapLoader().load("level1.tmx");
        loadCollisions(map);
        mapRenderer = new OrthogonalTiledMapRenderer(map, 1f / 16f);


        Texture mariTexture = new Texture("Spite_And_Textures/Mari/mari02.png");
        TextureRegion[] regions = TextureRegion.split(mariTexture, 18, 34)[0];
        stand = new Animation<TextureRegion>(0, regions[0]);



        world.setContactListener(new ContactListener() {
            @Override
            public void beginContact(Contact contact) {
                if ("foot".equals(contact.getFixtureA().getUserData()) || "foot".equals(contact.getFixtureB().getUserData())) {
                    player.setGroundContacts(player.getGroundContacts()+1);
                }
            }

            @Override
            public void endContact(Contact contact) {
                if ("foot".equals(contact.getFixtureA().getUserData()) || "foot".equals(contact.getFixtureB().getUserData())) {
                    player.setGroundContacts(Math.max(0, player.getGroundContacts() - 1));
                }
            }

            @Override
            public void preSolve(Contact contact, Manifold oldManifold) {
            }

            @Override
            public void postSolve(Contact contact, ContactImpulse impulse) {
            }
        });
    }

    private void loadCollisions(TiledMap map) {
        TiledMapTileLayer layer = (TiledMapTileLayer) map.getLayers().get("walls");
        if (layer == null) return;

        int layerWidth = layer.getWidth();
        int layerHeight = layer.getHeight();
        boolean[][] visited = new boolean[layerHeight][layerWidth];

        BodyDef bodyDef = new BodyDef();
        bodyDef.type = BodyDef.BodyType.StaticBody;

        for (int i = 0; i < layerHeight; i++) {
            for (int j = 0; j < layerWidth; j++) {
                TiledMapTileLayer.Cell cell = layer.getCell(j, i);

                if (visited[i][j] || cell == null || cell.getTile() == null) {
                    visited[i][j] = true;
                    continue;
                }

                int boxWidth = 1;
                while (j + boxWidth < layerWidth && !visited[i][j + boxWidth]) {
                    TiledMapTileLayer.Cell next = layer.getCell(j + boxWidth, i);
                    if (next == null || next.getTile() == null) break;
                    boxWidth++;
                }

                int boxHeight = 1;
                boolean expand = true;
                while (i + boxHeight < layerHeight) {
                    for (int k = 0; k < boxWidth; k++) {
                        TiledMapTileLayer.Cell below = layer.getCell(j + k, i + boxHeight);
                        if (visited[i + boxHeight][j + k] || below == null || below.getTile() == null) {
                            expand = false;
                            break;
                        }
                    }
                    if (expand) {
                        boxHeight++;
                    } else {
                        break;
                    }
                }

                for (int k = 0; k < boxHeight; k++) {
                    for (int l = 0; l < boxWidth; l++) {
                        visited[i + k][j + l] = true;
                    }
                }

                bodyDef.position.set(j + boxWidth * 0.5f, i + boxHeight * 0.5f);
                Body wall = world.createBody(bodyDef);

                PolygonShape shape = new PolygonShape();
                shape.setAsBox(boxWidth * 0.5f, boxHeight * 0.5f);
                wall.createFixture(shape, 0f);
                shape.dispose();
            }
        }
    }

    @Override
    public void resize(int width, int height) {
        if (width <= 0 || height <= 0) return;
        viewport.update(width, height, true);
    }

    private void update(float deltaTime) {
        float inputX = 0f;
        if (Gdx.input.isKeyPressed(Input.Keys.A) || Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            inputX -= 1f;
        }
        if (Gdx.input.isKeyPressed(Input.Keys.D) || Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            inputX += 1f;
        }
        player.handleHorizontalMovement(inputX, deltaTime);

        if ((Gdx.input.isKeyJustPressed(Input.Keys.W) || Gdx.input.isKeyJustPressed(Input.Keys.UP))) {
            player.handleJump();
        }

        world.step(deltaTime, 6, 2);

        camera.position.x += (player.getBody().getPosition().x - camera.position.x) * 0.2f;
        camera.position.y += (player.getBody().getPosition().y - camera.position.y) * 0.2f;

        viewport.apply();
        camera.update();
        mapRenderer.setView(camera);


        Vector2 mousePos = new Vector2();
        mousePos.set(Gdx.input.getX(), Gdx.input.getY());
        viewport.unproject(mousePos);

        player.fireHook(mousePos.sub(player.getBody().getTransform().getPosition()).nor());
    }

    @Override
    public void render() {
        update(Gdx.graphics.getDeltaTime());

        ScreenUtils.clear(0f, 0f, 0f, 1f);

        mapRenderer.render();

//        TextureRegion frame = null;
//        frame = stand.getKeyFrame(0);
//        Batch batch = mapRenderer.getBatch();
//
//        batch.begin();
//        batch.draw(frame, player.getBody().getPosition().x - 0.5f, player.getBody().getPosition().y - 1f, 1, 2);
//        batch.end();

        debugRenderer.render(world, camera.combined);
    }

    @Override
    public void pause() {

    }

    @Override
    public void resume() {

    }

    @Override
    public void dispose() {
        if (world != null) world.dispose();
        if (mapRenderer != null) mapRenderer.dispose();
        if (map != null) map.dispose();
    }
}