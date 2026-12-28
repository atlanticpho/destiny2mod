"""Compose an owned FP action's exact bank-row layer route before FK/IK.

This entry never selects a weapon type or invents an engine clock. Context and
parameter producers belong to the caller. Unknown inputs stop conversion rather
than turning a dynamic source layer into a frame-zero animation. Plan output is
source analysis; only compose_frame executes source pose math, with explicit
available inputs. No resource installation or client launch occurs here.
"""
import argparse
import math
import struct
from pathlib import Path

from source_motion import read, write, sha
from source_layer_selection import typed_array
from source_layer_driver import decode_time, LayerClock
from source_activity_layers import parameter
from inspect_clips import array, inspect


class PlayerActionRoutes:
    def __init__(self, root):
        self.root = Path(root)
        native = self.root / 'converted/native'
        paths = list(native.glob('*_player_selectors.json'))
        if len(paths) != 1:
            raise ValueError('Expected one owned FP selector')
        self.selectors = read(paths[0])
        self.raw = {}
        self.links = {}
        for family in ('player_motion', 'player_layers'):
            path = self.root / 'source' / family / 'hash64_links.json'
            if path.exists():
                for row in read(path):
                    prior = self.links.setdefault(row['hash64'], row['target'])
                    if prior != row['target']:
                        raise ValueError('Conflicting owned FP Hash64 resolution')
        for field in ('source', 'bank', 'registry_source'):
            tag = self.selectors[field]
            if sha(self.load(tag)) != self.selectors['source_sha256'][tag]:
                raise ValueError('Owned FP selector provenance changed: ' + tag)
        discovery = read(self.root / 'converted/source_player_layer_discovery.json')
        self.reference = discovery['reference']
        self.table = self.load(self.reference['target'])
        if sha(self.table) != discovery['source_sha256']:
            raise ValueError('Owned FP layer-table provenance changed')
        self.program = read(self.root / 'converted/source_animation_parameters.json')
        if sha(self.load(self.program['tag'])) != self.program['sha256']:
            raise ValueError('Owned FP parameter-program provenance changed')
        self.dispatch = typed_array(self.table, 40, 2, 0x80800006)
        self.routes = typed_array(self.table, 56, 32, 0x808026A0)
        self.primary = typed_array(self.table, 8, 32, 0x808028F9)
        self.secondary = typed_array(self.table, 24, 24, 0x808028F6)
        bank = self.load(self.selectors['bank'])
        self.layer_names = [f'{struct.unpack_from("<I", bank, p)[0]:08X}'
                            for p in typed_array(bank, 72, 4, 0x80808AEA)]
        self.pool = []
        for at in typed_array(bank, 8, 16, 0x80808BDF):
            key = f'{struct.unpack_from("<Q", bank, at + 8)[0]:016X}'
            self.pool.append(dict(index=len(self.pool), hash64=key, clip=self.links[key]))
        self.registry = {int(k): v for k, v in self.selectors['token_registry'].items()}

    def load(self, tag):
        if tag not in self.raw:
            found = []
            for family in ('player_motion', 'player_layers'):
                path = self.root / 'source' / family / 'raw' / (tag + '.bin')
                if not path.exists():
                    continue
                data = path.read_bytes()
                if sha(data) != read(path.with_suffix('.json'))['sha256'].lower():
                    raise ValueError('Changed retained original FP source: ' + tag)
                found.append(data)
            if not found:
                raise ValueError('Missing retained original FP source: ' + tag)
            if any(data != found[0] for data in found[1:]):
                raise ValueError('Conflicting retained FP source: ' + tag)
            self.raw[tag] = found[0]
        return self.raw[tag]

    def conditions(self, node, context):
        checks = []
        for at in typed_array(self.table, node, 8, 0x8080290B):
            dimension, token = struct.unpack_from('<II', self.table, at)
            value = context.get(dimension)
            entry = self.registry.get(dimension, {}).get(value)
            checks.append(dict(dimension=dimension, token=f'{token:08X}', input=value,
                               matches=None if entry is None else f'{token:08X}' in entry['ancestors']))
        return checks

    def coordinates(self, node, vector):
        """Current 1769080 -> 9F8880 mode 3: direct XY, authored bounds.

        The serialized payload's first byte becomes spec.byte0. The selector
        is spec.byte1, written independently from the source node input_kind;
        interpreting the payload's first word as that selector picks the wrong
        native callback. Other modes require their actual source consumers.
        """
        from source_parameter_runtime import UnavailableInput
        if node['input_kind'] != 3:
            raise UnavailableInput('Original FP coordinate callback is not connected: '
                                   + str(node['input_kind']))
        if len(vector) != 4 or not all(math.isfinite(v) for v in vector):
            raise ValueError('Original FP coordinate input must be a finite float4')
        tag = self.links[node['coordinate_hash64']]
        raw = self.load(tag)
        offset = struct.unpack_from('<q', raw, 16)[0]
        if not offset or not 0 <= 16 + offset <= len(raw) - 20:
            raise ValueError('Original FP coordinate config payload is absent')
        payload = 16 + offset
        if payload < 4 or struct.unpack_from('<I', raw, payload - 4)[0] != 0x80808B1B:
            raise ValueError('Original FP coordinate config schema differs')
        bounds = struct.unpack_from('<4f', raw, payload + 4)
        if (not all(math.isfinite(v) for v in bounds) or
                bounds[0] > bounds[1] or bounds[2] > bounds[3]):
            raise ValueError('Invalid original FP coordinate bounds')
        return dict(coordinates=[min(bounds[1], max(bounds[0], vector[0])),
                                 min(bounds[3], max(bounds[2], vector[1]))],
            input_kind=3, runtime_spec_byte1=3, runtime_spec_byte0=raw[payload],
            bounds=list(bounds), source_config=tag,
            source_config_sha256=sha(raw), config_payload_offset=payload,
            spec_writer='01769080:0176938B..017693AE',
            dispatcher='009F8880', coordinate_consumer='0176A520 ->0176B980',
            runtime_storage='009DED00 ->009F9330 ->01769080; '
                            '009E0A10 ->009F9170 ->actor+750 ->0051D040 ->0174F690',
            input_producer_recovered=False)

    def action_output_constants(self, clip):
        """Specialize an actual failed action query's native constant output.

        Current 16E69C0 kind20 ->9E25E0/9E1CF0 searches the active clips'
        raw90 named channels. 9E15F0 distinguishes source282A (literal) from
        source282B (previous-or-literal). Only the former is admitted here,
        and only for this wrapper's explicit single active source action.
        9E1160 publishes these same output rows through 8080291C/16E4C80.
        """
        from source_motion import component_body
        component_tag = self.program['owner']['component']
        component = self.load(component_tag)
        body, schema = component_body(component)
        if schema != 0x8080263C:
            raise ValueError('Original FP parameter-output owner differs')
        outputs = typed_array(component, body + 0xD8, 56, 0x8080291D)
        program = self.load(self.program['tag'])
        refs = typed_array(program, 40, 8, 0x80802809)
        if len(outputs) != len(refs):
            raise ValueError('Original parameter outputs and getters disagree')
        raw_clip = self.load(clip)
        names = {f'{struct.unpack_from("<I", raw_clip, at)[0]:08X}'
                 for at in typed_array(raw_clip, 0x90, 4, 0x80800070)}
        result = {}
        for index, (output, ref) in enumerate(zip(outputs, refs)):
            owner, instance, config = struct.unpack_from('<IIQ', component, output)
            name, encoded = struct.unpack_from('<II', program, ref)
            if (owner != int(component_tag, 16) or instance != 0x8080291C or
                    struct.unpack_from('<I', component, output + 48)[0] != name or
                    struct.unpack_from('<IIQ', component, config) !=
                    (owner, 0x8080291D, output)):
                raise ValueError('Original named output getter/backlink differs')
            key = f'{encoded >> 16}:{encoded & 65535}'
            row = self.program['parameters'][key]
            if row['hash'] != f'{name:08X}':
                raise ValueError('Original output name and source parameter differ')
            if row['status'] != 'action_input' or row['input_hash'] in names:
                continue
            # The original output's accessor has one actual native selector,
            # 8080291C:0 ->16E4C80. Other output interfaces need their own proof.
            if struct.unpack_from('<I', component, output + 24)[0] != 0x80C3A77B:
                continue
            at = row['offset'] + 16
            relative = struct.unpack_from('<q', program, at)[0]
            if not relative:
                continue
            fallback = at + relative
            if not 4 <= fallback <= len(program) - 16:
                raise ValueError('Original action fallback outside source')
            if struct.unpack_from('<I', program, fallback - 4)[0] != 0x8080282A:
                continue
            value = list(struct.unpack_from('<4f', program, fallback))
            if not all(math.isfinite(v) for v in value):
                raise ValueError('Nonfinite original action constant fallback')
            result[f'{name:08X}'] = dict(value=value, parameter=key,
                input_hash=row['input_hash'], active_clip=clip,
                original_named_channels=sorted(names), output_index=index,
                output_record=output, program_output_record=ref,
                fallback_schema='8080282A', fallback_offset=fallback,
                native_failure_consumer='016E69C0(kind20) ->009E25E0 ->009E1CF0',
                native_constant_consumer='009E15F0:009E1678..009E1689; '
                                         '02A99348 ->03EE0080 =8080282A',
                native_output_consumer='009E1160 ->8080291C:0/016E4C80',
                source_accessor='80C3A77B',
                source_accessor_sha256='ef9af2e653a042218d94669d2b9ab1560954852fcc7fe2a500b976b3215b5a4f',
                scope='explicit MC single active source action; no fabricated successful action input')
        return result

    def plan(self, action, bank_row, context):
        """Keep a caller-selected candidate distinct from a verified input writer."""
        context = {int(k): v for k, v in context.items()}
        candidates = [choice for row in self.selectors['actions']
                      if action in row['names'] or action == row['action_hash']
                      for group in row['choices'] for choice in group
                      if choice['bank_row'] == bank_row]
        if not candidates or len({c['clip'] for c in candidates}) != 1:
            raise ValueError('No unique owned action/bank-row candidate')
        choice = candidates[0]
        if not 0 <= bank_row < len(self.dispatch):
            raise ValueError('FP action bank row outside layer dispatch')
        index = struct.unpack_from('<H', self.table, self.dispatch[bank_row])[0]
        result = dict(action=action, bank_row=bank_row, source_clip=choice['clip'],
                      context={str(k): v for k, v in context.items()},
                      input_assignment_verified=False, route_index=index, layers=[],
                      source_layer_table=self.reference['target'],
                      source_layer_sha256=sha(self.table), source_parameter_program=self.program['tag'],
                      original_activity_producer_recovered=False, runtime_installed=False)
        if index == 65535:
            return result
        if index >= len(self.routes):
            raise ValueError('FP action route outside source table')
        route = self.routes[index]
        result['route_offset'] = route
        for family, table, displacement in [('primary', self.primary, 0),
                                             ('secondary', self.secondary, 16)]:
            for edge in typed_array(self.table, route + displacement, 4, 0x808026A2):
                group, layer = struct.unpack_from('<HH', self.table, edge)
                descriptor = table[layer]
                name = f'{struct.unpack_from("<I", self.table, descriptor + 16)[0]:08X}'
                layer_id = struct.unpack_from('<H', self.table, descriptor + 20)[0]
                if self.layer_names[layer_id] != name:
                    raise ValueError('Owned FP route/bank layer identity differs')
                groups = array(self.table, descriptor, 16)
                trace = []
                selected = None
                for node in typed_array(self.table, groups[group],
                                        80 if family == 'primary' else 72,
                                        0x80802905 if family == 'primary' else 0x80802900):
                    checks = self.conditions(node, context)
                    trace.append(dict(node_offset=node, conditions=checks))
                    if any(c['matches'] is False for c in checks):
                        continue
                    if any(c['matches'] is None for c in checks):
                        raise ValueError('Unbound original FP layer condition')
                    selected = dict(node_offset=node, weight_mode=self.table[node + 32],
                                    literal_weight=struct.unpack_from('<f', self.table, node + 36)[0],
                                    weight_parameter=parameter(self.table, node + 40), pool=[])
                    for p in typed_array(self.table, node + 16, 8, 0x8080290C):
                        pool, weight = struct.unpack_from('<If', self.table, p)
                        selected['pool'].append(dict(**self.pool[pool], choice_weight=weight))
                    if family == 'primary':
                        key = f'{struct.unpack_from("<Q", self.table, node + 72)[0]:016X}'
                        selected.update(source_clip=self.links[key], clock=decode_time(self.table, node))
                    else:
                        selected.update(vector_parameter=parameter(self.table, node + 50),
                                        input_kind=self.table[node + 48],
                                        coordinate_hash64=f'{struct.unpack_from("<Q", self.table, node + 64)[0]:016X}')
                    break
                result['layers'].append(dict(family=family, source_index=layer,
                    layer_id=layer_id, name_hash=name, group=group,
                    descriptor_flags=self.table[descriptor + 22],
                    selected=selected, condition_trace=trace))
        return result


class PlayerRouteComposer:
    def __init__(self, assets, parameters, coordinate_provider=None):
        self.assets = assets
        self.parameters = parameters
        self.clocks = LayerClock()
        self.coordinate_provider = coordinate_provider or assets.coordinates

    def read(self, key, activity):
        # A source fallback may initialize a missing provider's parameter. That
        # does not close its producer or authorize a complete-action export.
        from source_parameter_runtime import UnavailableInput
        pending = [key]
        seen = set()
        while pending:
            current = pending.pop()
            if current in seen:
                continue
            seen.add(current)
            row = self.parameters.rows[current]
            pending.extend(row['dependencies'])
            status = row['status']
            supplied = (status == 'expression' or
                        status == 'engine_input' and row['engine_kind_raw'] in self.parameters.engine or
                        status == 'property_input' and row['property_hash'] in self.parameters.properties or
                        status == 'action_input' and row['input_hash'] in self.parameters.action_inputs.get(activity, {}))
            if not supplied:
                raise UnavailableInput('Original FP route provider is not connected: ' + current)
        return self.parameters.read(key, activity)

    def compose_frame(self, motion, plan, frame, activity, dt, *,
                      properties=None, engine=None, actions=None):
        """Use supplied real inputs and collect the complete native auxiliary stack.

        The MC single-action actor contributes weight/fade=1. This is the same
        explicit host policy as CurrentWeaponMotion, not a live D2 scheduler.
        This entry starts the single-action parameter epoch with its actual
        source-frame progress. Other inputs must come from their real owners.
        """
        tag = plan['source_clip']
        raw = motion.decoder.read_raw(tag)
        if raw != self.assets.load(tag):
            raise ValueError('FP decoder/action source differs')
        from source_activity_phase import phase_at_source_frame, ENGINE_KIND, PARAMETER_HASH
        activity_phase = phase_at_source_frame(frame, raw)
        inputs = dict(engine or {})
        if ENGINE_KIND in inputs:
            raise ValueError('FP activity phase is owned by the actual primary source frame')
        inputs[ENGINE_KIND] = [activity_phase] * 4
        output_constants = self.assets.action_output_constants(tag)
        property_inputs = dict(properties or {})
        from source_parameter_runtime import vector as input_vector
        for name, proof in output_constants.items():
            if name in property_inputs and input_vector(property_inputs[name]) != proof['value']:
                raise ValueError('Host input overrides an original owned action output: ' + name)
            property_inputs[name] = proof['value']
        self.parameters.begin(dt, properties=property_inputs, engine=inputs, actions=actions)
        source_layers = [dict(layer_id=0, weight=1.,
                             sources=[dict(clip=raw, frame=frame, weight=1.)])]
        self.clocks.begin()
        trace = []
        for layer in sorted(plan['layers'], key=lambda row: row['layer_id']):
            node = layer['selected']
            if node is None:
                continue
            weight = node['literal_weight'] if node['weight_mode'] == 1 else min(1., max(0.,
                self.read(node['weight_parameter'], activity)[0]))
            if not math.isfinite(weight) or not 0 <= weight <= 1:
                raise ValueError('Original FP layer weight outside compositor range')
            entry = dict(layer_id=layer['layer_id'], family=layer['family'],
                         node_offset=node['node_offset'], effective_weight=weight)
            trace.append(entry)
            if weight == 0:
                continue
            if layer['family'] == 'secondary':
                from current_pose_space import sample as pose_space_sample, authored_mode
                from source_parameter_runtime import UnavailableInput
                if len(node['pool']) != 1:
                    raise ValueError('Original FP pose-space layer needs a multi-clip pool accumulator')
                pool = node['pool'][0]
                pool_weight = pool['choice_weight']
                if not math.isfinite(pool_weight) or pool_weight < 0:
                    raise ValueError('Invalid original FP pose-space pool weight')
                if pool_weight == 0:
                    continue
                data = self.assets.load(pool['clip'])
                if authored_mode(data) == -1:
                    # 174FB95 rejects -1 from D79890; a time clip without
                    # coordinate data is not a zero-mode pose-space layer.
                    entry.update(source_clip=pool['clip'],
                                 source_qualification='no_original_coordinate_block',
                                 skipped_by_original_consumer='0174FB95')
                    continue
                vector = self.read(node['vector_parameter'], activity)
                if self.coordinate_provider is None:
                    raise UnavailableInput('Original FP vector-to-coordinate producer is not connected: '
                                           + node['vector_parameter'])
                coordinates = self.coordinate_provider(node, vector)
                sampled = pose_space_sample(motion.vm, data, coordinates['coordinates'])
                # 1756BD0..1756BF6 multiplies sampler, pool, and outer layer
                # contributions before 51D7C0 appends all samples to one layer.
                # The single-pool total is the outer compositor weight; the
                # triangle weights remain individual normalized source weights.
                effective = min(1., weight * pool_weight)
                source_layers.append(dict(layer_id=layer['layer_id'], weight=effective,
                    sources=[dict(clip=data, frame=s['frame'], weight=s['weight'])
                             for s in sampled['samples']]))
                entry.update(source_clip=pool['clip'], pool_weight=pool_weight,
                    total_layer_weight=effective, vector=vector,
                    coordinate_producer=coordinates, sampler=sampled,
                    source_contributions=[dict(frame=s['frame'], sampler_weight=s['weight'],
                        contribution=weight * pool_weight * s['weight']) for s in sampled['samples']],
                    auxiliary_policy='same original weighted samples collected by 00519D60')
                continue
            source = node['source_clip']
            if (len(node['pool']) != 1 or node['pool'][0]['clip'] != source or
                    node['pool'][0]['choice_weight'] != 1):
                raise ValueError('Original FP layer needs its weighted clip-choice producer')
            data = self.assets.load(source)
            header = inspect(data, source)
            clock = node['clock']
            # LayerClock otherwise reproduces a failed native lookup as old
            # time/initial zero. That is not a recovered dynamic action here.
            if clock['mode'] != 1:
                self.read(clock['parameter'], activity)
            identity = (activity, plan['bank_row'], layer['layer_id'], node['node_offset'])
            seconds = self.clocks.sample(identity, clock, (header['frames'] - 1) / 30.,
                                        dt, self.parameters, activity)
            layer_frame = seconds * 30.
            source_layers.append(dict(layer_id=layer['layer_id'], weight=weight,
                                      sources=[dict(clip=data, frame=layer_frame, weight=1.)]))
            entry.update(source_clip=source, source_frame=layer_frame, source_sha256=sha(data),
                         auxiliary_policy='same original weighted layer collected by 00519D60')
        values, stack_proof = motion.vm.sample_stack(motion.decoder.rig, source_layers,
            initial=motion.base_controls if raw[0x181] else None)
        composition = dict(whole_stack=stack_proof, bank_row=plan['bank_row'],
                           route_index=plan['route_index'], layers=trace,
                           activity_phase=dict(engine_kind=ENGINE_KIND,
                               parameter_hash=PARAMETER_HASH, source_frame=frame,
                               value=activity_phase, producer='016DFBE0 ->01752520; 016E69C0 kind1',
                               adapter='same selected primary action source frame; authored duration scale cancels in the ratio'),
                           activity_policy='explicit MC single-action weight=1/fade=1',
                           original_action_constant_outputs=output_constants,
                           input_assignment_verified=plan['input_assignment_verified'])
        return motion.finish_controls(tag, frame, values, composition,
                                      source_layers=source_layers, shared_hold_retarget=False)


if __name__ == '__main__':
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('root', type=Path)
    parser.add_argument('--action', required=True)
    parser.add_argument('--bank-row', required=True, type=int)
    parser.add_argument('--context', action='append', default=[], metavar='DIMENSION=TOKEN')
    parser.add_argument('--output', required=True, type=Path)
    args = parser.parse_args()
    context = dict(value.split('=', 1) for value in args.context)
    write(args.output, PlayerActionRoutes(args.root).plan(args.action, args.bank_row, context))
