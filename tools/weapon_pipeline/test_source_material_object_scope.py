"""Owned source ADS interpolation and namespace routing, without guessed prism inputs."""
import copy
import unittest
from source_material_object_scope import resolve


def source():
    return [dict(id='pattern:ROOT:G',owner='ROOT',kind='pattern',component='G',sha256='a'*64,
        channels={
            '79FD498A':dict(index=145,hash='79FD498A',status='engine_leaf'),
            '64590948':dict(index=94,hash='64590948',status='decoded',expression=dict(op='input',kind='object_channel',key='79FD498A'))},
        namespace_tables=dict(local=[dict(namespace='811C9DC5',hash='64590948',target_hash='64590948',channel_index=94)],
            parent=[dict(namespace='5F6317D5',hash='43A361CE',target_hash='79FD498A',channel_index=145)],external=[])),
        dict(id='entity:CHILD:C',owner='CHILD',kind='entity',component='C',sha256='b'*64,
            channels={'64590948':dict(index=0,hash='64590948',status='engine_leaf')},
            namespace_tables=dict(local=[],parent=[dict(namespace='811C9DC5',hash='64590948',target_hash='64590948',channel_index=0)],external=[]))]


class OwnedParentAim(unittest.TestCase):
    def resolve(self,objects):return resolve(objects,'CHILD',{'64590948'})
    def test_admits_exact_parent_identity_and_selected_export(self):
        graph=self.resolve(source())
        self.assertEqual({'79FD498A':'mc_fp_iron_sight'},graph['objects'][0]['engine_inputs'])
        self.assertEqual([94,145],[c['index']for c in graph['objects'][0]['channels']])
        self.assertEqual('pattern:ROOT:G',graph['objects'][1]['imports'][0]['source_object'])
        self.assertFalse(graph['native_handles_recovered'])
    def test_same_hash_wrong_namespace_is_rejected(self):
        objects=source();objects[0]['namespace_tables']['parent'][0]['namespace']='811C9DC5'
        with self.assertRaises(ValueError):self.resolve(objects)
    def test_wrong_named_parent_key_is_rejected(self):
        objects=source();objects[0]['namespace_tables']['parent'][0]['hash']='9F03B41A'
        with self.assertRaises(ValueError):self.resolve(objects)
    def test_wrong_target_key_is_rejected(self):
        objects=source();root=objects[0];row=root['channels'].pop('79FD498A');row['hash']='9F03B41A';root['channels']['9F03B41A']=row
        root['channels']['64590948']['expression']['key']='9F03B41A';root['namespace_tables']['parent'][0]['target_hash']='9F03B41A'
        with self.assertRaises(ValueError):self.resolve(objects)
    def test_selected_child_cannot_invent_actor_parent(self):
        objects=source();objects[0]['kind']='entity'
        with self.assertRaises(ValueError):self.resolve(objects)
    def test_original_export_must_not_compete_with_host_adapter(self):
        objects=source();extra=copy.deepcopy(objects[1]);extra['id']='other';extra['owner']='OTHER'
        extra['namespace_tables']['local']=[dict(namespace='5F6317D5',hash='43A361CE',target_hash='64590948',channel_index=0)];objects.append(extra)
        with self.assertRaises(ValueError):self.resolve(objects)
    def test_duplicate_selected_writer_is_rejected(self):
        objects=source();extra=copy.deepcopy(objects[0]);extra['id']='other';extra['owner']='OTHER';objects.append(extra)
        with self.assertRaises(ValueError):self.resolve(objects)
    def test_original_interpolator_is_not_collapsed_to_ads_alias(self):
        objects=source();original=dict(mode=2,schema='808095B9',initial=[0]*4,state_index=-1,spec=dict(mode=2,algorithm='bounded_linear',rates=[8,2.5]))
        objects[0]['channels']['64590948']['interpolation']=original
        graph=self.resolve(objects);actual=graph['objects'][0]['channels'][0]['interpolation']
        self.assertEqual(original,actual);self.assertIsNot(original,actual)
    def test_absent_original_parent_is_rejected(self):
        objects=source();objects[0]['namespace_tables']['parent']=[]
        with self.assertRaises(ValueError):self.resolve(objects)


if __name__=='__main__':unittest.main()
