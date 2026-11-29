"""Validate blockstate variants, registered item roots, parent/texture chains and real sprites."""
import json

def location(value):
    return value if ":" in value else "minecraft:" + value

class Models:
    def __init__(self, mod, vanilla):
        self.archives = {"mfqm": mod, "minecraft": vanilla}
        self.models = {}

    def resolve(self, key):
        if key in self.models:
            return self.models[key]
        current = location(key)
        chain, textures = [], {}
        elements = None
        while current not in {"minecraft:builtin/generated", "minecraft:builtin/entity"}:
            if current in chain:
                raise ValueError("Model parent cycle: " + current)
            chain.append(current)
            ns, path = current.split(":")
            doc = json.loads(self.archives[ns].read(f"assets/{ns}/models/{path}.json"))
            for k, v in doc.get("textures", {}).items():
                textures.setdefault(k, v)
            if elements is None:
                elements = doc.get("elements")
            if "parent" not in doc:
                break
            current = location(doc["parent"])

        def sprite(value):
            seen = set()
            while value.startswith("#"):
                if value in seen:
                    raise ValueError("Texture alias cycle: " + value)
                seen.add(value)
                value = textures[value[1:]]
            ns, path = location(value).split(":")
            self.archives[ns].getinfo(f"assets/{ns}/textures/{path}.png")
            return location(value)

        faces = {}
        for element in elements or []:
            for side, face in element["faces"].items():
                faces.setdefault(side, set()).add(sprite(face["texture"]))
        result = dict(chain=chain, textures={k:sprite(v) for k,v in textures.items()},
                      faces={k:sorted(v) for k,v in faces.items()})
        self.models[key] = result
        return result

    def registry(self, runtime):
        def walk(value):
            if isinstance(value, list):
                for item in value:
                    yield from walk(item)
            if isinstance(value, dict):
                if "model" in value:
                    yield value["model"]
                for item in value.values():
                    yield from walk(item)
        mod = self.archives["mfqm"]
        roots = {"mfqm:item/"+k.split(":")[1] for k in runtime["ITEM"]}
        world = {}
        for k in runtime["BLOCK"]:
            path = "assets/mfqm/blockstates/"+k.split(":")[1]+".json"
            world[k] = json.loads(mod.read(path))
            roots.update(walk(world[k]))
        reachable = {node for model in roots for node in self.resolve(model)["chain"]}
        files = {p[19:-5] for p in mod.namelist() if p.startswith("assets/mfqm/models/") and p.endswith(".json")}
        orphan = {name for name in files if "mfqm:"+name not in reachable}
        if orphan:
            raise ValueError(("orphan models",sorted(orphan)))
        return world
