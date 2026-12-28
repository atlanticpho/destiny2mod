"""Read-only classify current source edges; resource counts are not runtime proof."""
import argparse
from collections import Counter,defaultdict
from pathlib import Path
import prepare_solar_grenade_field_owner as base

FULL=base.EV/'solar_grenade_full_source_closure_run1'


def main():
    p=argparse.ArgumentParser(description=__doc__);p.add_argument('--out',type=Path,required=True);a=p.parse_args()
    if a.out.exists():raise FileExistsError('Fresh resource ownership audit required')
    a.out.mkdir(parents=True)
    graph_path=FULL/'recursive_owned_work_run23/report.json';queue_path=FULL/'recursive_dependency_queue_run21/report.json'
    delta_path=FULL/'dynamic_particle_closure_run1/report.json';graph=base.read(graph_path);queue=base.read(queue_path);delta=base.read(delta_path)
    cpu=base.read(delta['merged_CPU_inventory']['path']);adj=defaultdict(set)
    for edge in graph['edges']:adj[edge['source'].split(':work')[0]].add(edge['target'])
    reached=set(graph['root_wrapper_tags']);pending=list(reached)
    while pending:
        for child in adj[pending.pop()]:
            if child not in reached:reached.add(child);pending.append(child)
    particles=set(graph['particle_references']);root_path_particles=particles&reached;extra_particles=particles-reached
    literal=[e for e in queue['edges']if e['role']!='declared_LUT_texture_actual_branch_requires_AST']
    declared=[e for e in queue['edges']if e['role']=='declared_LUT_texture_actual_branch_requires_AST']
    literal_tags={e['target']for e in literal};declared_tags={e['target']for e in declared}
    actual_rows={r['particle']for r in cpu['rows']};actual_programs={r['program']for r in cpu['rows']}
    if actual_rows!=particles or actual_programs!=set(cpu['programs']):raise ValueError('CPU inventory contains unowned/missing particle programs')
    aliases=defaultdict(list)
    for row in cpu['rows']:aliases[row['program']].append(row['particle'])
    old_graph=base.read(FULL/'recursive_owned_work_run21/report.json');old_queue=base.read(FULL/'recursive_dependency_queue_run19/report.json')
    old_cpu=base.read(FULL/'recursive_particle_CPU_decode_run9/report.json')
    fallback=Path('E:/A2/solar_c304_child_closure_20261013_run7/report.json')
    base.save(a.out/'report.json',dict(item=2216698406,tool=base.ref(__file__),
        latest_graph=base.ref(graph_path),latest_queue=base.ref(queue_path),dynamic_closure=base.ref(delta_path),
        source_graph_classification=dict(fixed_roots=graph['root_wrapper_tags'],
            literal_graph_path_particles=sorted(root_path_particles),literal_graph_path_particle_count=len(root_path_particles),
            conditional_additional_entry_particles=sorted(extra_particles),conditional_additional_entry_particle_count=len(extra_particles),
            additional_entry='80C3293C',source_field='80C304C0 body2AA1+240/file4336 h643690397A80450000',
            business_consumer='BE76B0 fallbackdef240 ->BE4500',formal_source=base.ref(fallback),
            protected_prefix_full_reachability_closed=False,
            nested_child='C3293C ->359DC Work0/1 ->3F31 ref8 hash3496B1E69EDE0000 ->C3A65F',
            literal_graph_paths_are_not_unconditional_cast_emissions=True),
        typed_queue_classification=dict(all_edges=len(queue['edges']),all_unique_tags=len(queue['extraction_tags']),
            literal_known_field_edges=len(literal),literal_known_field_unique_tags=len(literal_tags),
            declared_LUT_branch_pending_edges=len(declared),declared_LUT_unique_tags=sorted(declared_tags),
            tag_sets_overlap=sorted(literal_tags&declared_tags),edge_role_counts=dict(Counter(e['role']for e in queue['edges'])),
            candidate_kind='18 declared LUT references are preserved conservatively; actual TFX/native consumers decide whether each is used',
            arbitrary_aligned_hash_scan_used=False,global_folder_inventory_counted_as_owned=False),
        CPU_classification=dict(particle_rows=len(cpu['rows']),unique_programs=len(cpu['programs']),
            particle_set_exactly_equals_current_graph=True,program_set_exactly_equals_particle_slot0=True,
            additional_old_candidate_programs=0,aliases={k:v for k,v in aliases.items()if len(v)>1},
            source_ownership_is_not_exclusive_use_by_this_skill=True),
        net_change=dict(particles=len(particles)-len(old_graph['particle_references']),
            CPU_programs=len(cpu['programs'])-len(old_cpu['programs']),
            queue_unique_tags=len(queue['extraction_tags'])-len(old_queue['extraction_tags']),
            queue_edges=len(queue['edges'])-len(old_queue['edges']),GPU_materials=4,GPU_stages=5,new_native_textures=0,
            dynamic_particles=['80C33ED4','80C310B6']),
        rejected_generations=dict(graph22='Incomplete replay omitted prior explicit wrapper inputs and lookup folders',
            queue20='Derived from rejected graph22; its false missing list is not a resource discovery',
            generation_failure_receipts_preserved=True),
        shared_dependency_boundary=['Original shaders, textures and common wrappers can be reused by other skills; incoming source links prove dependency, not exclusivity',
            'Shared render globals supply only consumer-selected pipelines/scopes to the port; the complete global library is not counted as Solar-owned effects',
            'Source package index/native executable/global asset search are research containers, not ownership lists',
            'Actual MC scene/camera/settings bridge is separate from original skill-owned resources'],
        remaining_frontier_counts=dict(Counter(r['kind']for r in graph['frontier'])),
        source_only=True,resources_reextracted=False,formulas_evaluated=False,callbacks_executed=False,compiled=False,
        VM_run=False,GL_run=False,MC_run=False,runtime_admitted=False,whole_skill_test_allowed=False,complete_skill=False))
    print(dict(root_field_paths=len(root_path_particles),conditional_additional=len(extra_particles),
        literal_edges=len(literal),declared_LUT_edges=len(declared),CPU_exact=True,source_only=True))


if __name__=='__main__':main()
