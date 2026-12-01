"""Pair actual legacy world icons with observed modern default surfaces. Keep unsupported cases."""
from collections import defaultdict
from audit import ROOT, LOG, CHECK, CAT, SIDES, legacy_sprite, load, dump, write, short

def run():
    old=load(LOG/'legacy-world.json')
    modern=load(LOG/'private-en-world.json')
    catalog=load(ROOT/'forge-1.20.1/src/main/resources/data/mfqm/legacy_block_catalog.json')
    by_id={r['legacy_id']:r for r in catalog}
    groups=defaultdict(list)
    for state in modern:groups[state['expected'].split('{')[1].split('}')[0]].append(state)
    rows=[]
    for r in old:
        spec=by_id[r['expected'].split(':')[1]]
        id='mfqm:'+spec['id']
        options=groups[id]
        if len(options)>1:
            # Select an explicit modern counterpart; never accept any matching alternative.
            defaults={'depth':'0','level':'0','type':'top','waterlogged':'false','filled':'false','axis':'y'}
            def default(state):
                props=state['expected'].split('[')[1].removesuffix(']').split(',')
                return all(defaults.get(k)==v for k,v in (p.split('=') for p in props))
            options=[s for s in options if default(s)]
        status='NOT_COMPARED';mode='';observed=[];state={}
        if r['observed']!=r['expected'] or r['metadata']!=0:status='LEGACY_STATE_CHANGED'
        elif len(options)==1:
            state=options[0]
            if state['expected']!=state['observed']:status='MODERN_STATE_CHANGED'
            elif spec['fluid'] and state.get('fluid_still'):
                mode='still/flow';observed=[state['fluid_still']]*2+[state['fluid_flow']]*4
                status='FACE_BINDINGS_MATCH' if observed==[legacy_sprite(s) for s in r['faces']] else 'DIFFERENT_FACE_BINDINGS'
            elif state['render_shape']=='MODEL':
                mode='baked quads'
                quads={s.rsplit('@',1)[0] for s in state['quads']}
                observed=sorted(quads)
                status='FACE_BINDINGS_MATCH' if all(side+'='+legacy_sprite(s) in quads for side,s in zip(SIDES,r['faces'])) else 'DIFFERENT_OR_SPECIAL_GEOMETRY'
        rows.append(dict(legacy=r['expected'],old_observed=r['observed'],old_metadata=r['metadata'],old_position=short(r['position']),
                         original_color=r['color'],old_faces=short(r['faces']),id=id,state=state.get('expected',''),renderer=mode,
                         modern_surfaces=short(observed),status=status,visual_equivalence='NOT_ESTABLISHED'))
    write(CAT/'LEGACY_WORLD_FACES.csv',rows)
    return {'legacy_world_states_requested':len(old),'legacy_world_meta0_retained':sum(r['observed']==r['expected'] and r['metadata']==0 for r in old),
            'legacy_world_face_binding_sets_matched':sum(r['status']=='FACE_BINDINGS_MATCH' for r in rows)}
if __name__=='__main__':
    counts=load(CHECK/'R1_1_COVERAGE.json');counts.update(run());dump(CHECK/'R1_1_COVERAGE.json',counts)
