def build_goose_geo(filename, neck_h, head_y, elder=False):
    head_cubes = list((
        {"origin": list((-2, head_y, -8)), "size": list((4, 4, 4.5)), "uv": list((0, 0))},
        {"origin": list((-1.5, head_y, -11.5)), "size": list((3, 2, 3.5)), "uv": list((18, 0))}
    ))
    if elder:
        head_cubes.append({"origin": list((-1.4, head_y + 2.2, -9.2)), "size": list((2.8, 2.5, 2.6)), "uv": list((50, 2))})
        head_cubes.append({"origin": list((-1.2, head_y - 2.6, -7.8)), "size": list((2.4, 2.8, 3.6)), "uv": list((50, 5))})

    bones = list((
        {"name": "root", "pivot": list((0, 0, 0))},
        {"name": "body", "parent": "root", "pivot": list((0, 8, 0)), "cubes": list((
            {"origin": list((-4, 5, -6)), "size": list((8, 7, 12)), "uv": list((0, 14))},
            {"origin": list((-2.5, 8, 6)), "size": list((5, 3, 4)), "uv": list((28, 14))}
        ))},
        {"name": "neck", "parent": "body", "pivot": list((0, 10, -5)), "cubes": list((
            {"origin": list((-1.6, 10, -7)), "size": list((3.2, neck_h, 3.2)), "uv": list((0, 34))}
        ))},
        {"name": "head", "parent": "neck", "pivot": list((0, head_y, -5.5)), "cubes": head_cubes},
        {"name": "wing_l", "parent": "body", "pivot": list((4.2, 11, -2)), "cubes": list((
            {"origin": list((4, 5.5, -4)), "size": list((1.5, 6, 10)), "uv": list((28, 20))}
        ))},
        {"name": "wing_r", "parent": "body", "pivot": list((-4.2, 11, -2)), "cubes": list((
            {"origin": list((-5.5, 5.5, -4)), "size": list((1.5, 6, 10)), "uv": list((28, 20))}
        ))},
        {"name": "leg_l", "parent": "root", "pivot": list((2.2, 5, 0)), "cubes": list((
            {"origin": list((1.5, 0, -0.5)), "size": list((1.4, 5, 1.4)), "uv": list((4, 48))},
            {"origin": list((1.0, 0, -2.5)), "size": list((2.4, 0.6, 3.2)), "uv": list((10, 48))}
        ))},
        {"name": "leg_r", "parent": "root", "pivot": list((-2.2, 5, 0)), "cubes": list((
            {"origin": list((-2.9, 0, -0.5)), "size": list((1.4, 5, 1.4)), "uv": list((4, 48))},
            {"origin": list((-3.4, 0, -2.5)), "size": list((2.4, 0.6, 3.2)), "uv": list((10, 48))}
        ))}
    ))

    geo_obj = {
        "format_version": "1.12.0",
        "minecraft:geometry": list(({
            "description": {
                "identifier": "geometry.farm_goose",
                "texture_width": 64,
                "texture_height": 64,
                "visible_bounds_width": 2,
                "visible_bounds_height": 2,
                "visible_bounds_offset": list((0, 0.8, 0))
            },
            "bones": bones
        },))
    }
    write_json(f"{BASE}/geo/{filename}", geo_obj)

build_goose_geo("farm_goose.geo.json", 11, 20, False)
build_goose_geo("farm_goose_elder.geo.json", 11, 20, True)
build_goose_geo("farm_goose_gosling.geo.json", 6, 14, False)

anims_obj = {
    "format_version": "1.8.0",
    "animations": {
        "animation.farm_goose.idle": {
            "loop": True,
            "animation_length": 2.0,
            "bones": {
                "neck": {"rotation": {"0.0": list((0, 0, 0)), "1.0": list((4, 0, 0)), "2.0": list((0, 0, 0))}}
            }
        },
        "animation.farm_goose.walk": {
            "loop": True,
            "animation_length": 0.7,
            "bones": {
                "leg_l": {"rotation": {"0.0": list((-28, 0, 0)), "0.35": list((28, 0, 0)), "0.7": list((-28, 0, 0))}},
                "leg_r": {"rotation": {"0.0": list((28, 0, 0)), "0.35": list((-28, 0, 0)), "0.7": list((28, 0, 0))}},
                "body": {"rotation": {"0.0": list((0, 0, -4)), "0.35": list((0, 0, 4)), "0.7": list((0, 0, -4))}}
            }
        },
        "animation.farm_goose.stretch_wings": {
            "animation_length": 2.2,
            "bones": {
                "body": {"rotation": {"0.0": list((0, 0, 0)), "0.5": list((-48, 0, 0)), "1.7": list((-48, 0, 0)), "2.2": list((0, 0, 0))}},
                "wing_l": {"rotation": {"0.0": list((0, 0, 0)), "0.4": list((0, 0, -75)), "0.7": list((0, 0, -35)), "1.0": list((0, 0, -75)), "1.3": list((0, 0, -35)), "1.6": list((0, 0, -75)), "2.2": list((0, 0, 0))}},
                "wing_r": {"rotation": {"0.0": list((0, 0, 0)), "0.4": list((0, 0, 75)), "0.7": list((0, 0, 35)), "1.0": list((0, 0, 75)), "1.3": list((0, 0, 35)), "1.6": list((0, 0, 75)), "2.2": list((0, 0, 0))}}
            }
        },
        "animation.farm_goose.attack_hiss": {
            "loop": True,
            "animation_length": 0.5,
            "bones": {
                "neck": {"rotation": list((68, 0, 0))},
                "head": {"rotation": list((-55, 0, 0))},
                "wing_l": {"rotation": {"0.0": list((0, 0, -45)), "0.25": list((0, 0, -65)), "0.5": list((0, 0, -45))}},
                "wing_r": {"rotation": {"0.0": list((0, 0, 45)), "0.25": list((0, 0, 65)), "0.5": list((0, 0, 45))}}
            }
        },
        "animation.farm_goose.victory_call": {
            "animation_length": 1.6,
            "bones": {
                "neck": {"rotation": {"0.0": list((0, 0, 0)), "0.4": list((-25, 0, 0)), "1.2": list((-25, 0, 0)), "1.6": list((0, 0, 0))}},
                "head": {"rotation": {"0.0": list((0, 0, 0)), "0.4": list((-35, 0, 0)), "1.2": list((-35, 0, 0)), "1.6": list((0, 0, 0))}}
            }
        },
        "animation.farm_goose.dive_fish": {
            "animation_length": 1.6,
            "bones": {
                "body": {"rotation": {"0.0": list((0, 0, 0)), "0.4": list((85, 0, 0)), "1.2": list((85, 0, 0)), "1.6": list((0, 0, 0))}}
            }
        },
        "animation.farm_goose.preen": {
            "animation_length": 2.0,
            "bones": {
                "neck": {"rotation": {"0.0": list((0, 0, 0)), "0.5": list((35, 55, 0)), "1.5": list((35, -55, 0)), "2.0": list((0, 0, 0))}}
            }
        },
        "animation.farm_goose.sleep_one_leg": {
            "loop": "hold_on_last_frame",
            "animation_length": 0.8,
            "bones": {
                "leg_r": {"position": list((0, 2.5, 0)), "rotation": list((35, 0, 0))},
                "neck": {"rotation": list((25, 65, 0))},
                "head": {"rotation": list((-15, 25, 0))}
            }
        },
        "animation.farm_goose.sit_nest": {
            "loop": "hold_on_last_frame",
            "animation_length": 0.6,
            "bones": {
                "body": {"position": list((0, -3.5, 0))},
                "leg_l": {"position": list((0, 3.5, 0))},
                "leg_r": {"position": list((0, 3.5, 0))}
            }
        },
        "animation.farm_goose.eat_drink": {
            "loop": True,
            "animation_length": 0.6,
            "bones": {
                "neck": {"rotation": {"0.0": list((55, 0, 0)), "0.3": list((72, 0, 0)), "0.6": list((55, 0, 0))}}
            }
        }
    }
}
write_json(f"{BASE}/animations/farm_goose.animation.json", anims_obj)
print("Goose models, animations and textures ready!")

