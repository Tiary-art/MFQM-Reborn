"""Run independently of the private JAR. Exercise regressions caught during the R1.1 audit."""
import io
import json
import unittest
import zipfile
from audit import LOG, ROOT, load, pair
from model_graph import Models

class VisibleTests(unittest.TestCase):
    def archive(self, docs):
        buffer=io.BytesIO()
        with zipfile.ZipFile(buffer,'w') as z:
            for name,doc in docs.items():z.writestr('assets/mfqm/'+name,json.dumps(doc))
        return zipfile.ZipFile(buffer)

    def test_cycles_and_missing_sprite_rejected(self):
        for doc,exception in [({'parent':'mfqm:item/a'},ValueError),
                              ({'textures':{'particle':'#particle'}},ValueError),
                              ({'textures':{'particle':'mfqm:block/absent'}},KeyError)]:
            with self.archive({'models/item/a.json':doc}) as z:
                with self.assertRaises(exception):Models(z,z).resolve('mfqm:item/a')

    def test_parent_inherits_child_override(self):
        with self.archive({'models/item/a.json':{'parent':'mfqm:block/base','textures':{'top':'mfqm:block/ok'}},
                           'models/block/base.json':{'textures':{'particle':'#top'}},'textures/block/ok.png':''}) as z:
            self.assertEqual(Models(z,z).resolve('mfqm:item/a')['textures']['particle'],'mfqm:block/ok')

    def test_orphan(self):
        with self.archive({'models/item/unused.json':{}}) as z:
            with self.assertRaises(ValueError):Models(z,z).registry({'ITEM':[],'BLOCK':[]})

    def test_nbt_join(self):
        old=[{'legacy_registry_name':'Mud','old_damage':str(x),'modern_registry_id':'mfqm:mud'} for x in [0,2]]
        new=[{'id':'mfqm:mud','nbt':''},{'id':'mfqm:mud','nbt':'{BlockStateTag:{depth:"2"}}'}]
        self.assertEqual(list(pair(old,new)),list(zip(old,new)))
        with self.assertRaises(ValueError):list(pair(old,new+new))

    def test_names_follow_actual_stack(self):
        oracle=load(LOG/'legacy-candidates.json')
        langs=load(ROOT/'forge-1.20.1/src/main/resources/assets/mfqm/lang/en_us.json')
        for key,id in [('MFQM:SoftGravel#1','item.mfqm.soft_gravel_1'),('MFQM:Moor#0','block.mfqm.moor')]:
            self.assertEqual(oracle[key]['name'],langs[id])

    def test_wax_faces_and_fluid_flat_dispatch(self):
        rows=load(LOG/'legacy-candidates.json')
        self.assertEqual([f.split(':')[1] for f in rows['MFQM:Wax#0']['faces']],['Wax0','Wax0']+['Wax0S']*4)
        self.assertFalse(rows['MFQM:Slurry#0']['inventory_3d'])

if __name__=='__main__':unittest.main()
