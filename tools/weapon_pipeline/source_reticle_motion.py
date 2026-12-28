"""Original reticle movement constants, with explicit MC engine leaf units."""
from source_object_channels import load


def compile_motion(root):
    owners=[g for g in load(root) if '0E36F79F' in g['channels']]
    if len(owners)!=1:raise ValueError('Missing unique reticle movement channel owner')
    graph=owners[0];channels=graph['channels']
    total=channels['0E36F79F'];look=channels['292FEA2C'];movement=channels['7EEFAD12']
    if (total['bytecode']!='4a004a01012a4c00' or total['inputs']!=['292FEA2C','7EEFAD12']
        or look['bytecode']!='4a002900184200044a002955184201040c42020d42030e2d2a29004c00'
        or movement['bytecode']!='4a00290042000329004c00'):
        raise ValueError('Unverified reticle movement expression layout')
    scales=[look['constants'][0][0],look['constants'][1][0],movement['constants'][0][0]]
    if not all(0<v<100 for v in scales):raise ValueError('Invalid source reticle motion constants')
    return dict(parameters=scales,component=graph['component'],sha256=graph['sha256'],
        channels=[dict(hash=c['hash'],offset=c['offset'],bytecode=c['bytecode'],constants=c['constants'],
                       interpolation=c.get('interpolation')) for c in (total,look,movement)],
        source='saturate(length(abs(look.xy)/source_divisors)+smoothed(movement*source_weight))',
        mc_adapter='look radians per MC tick; normalized movement keys; native engine input units and mode7 movement smoothing not reproduced')
