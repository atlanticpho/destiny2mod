import unittest
from decode_action_selectors import select


def node(token, result, greater=-1, less=-1):
    return dict(name_hash=token, result=result, greater=greater, less=less, names=[])


class EntryFallbackTests(unittest.TestCase):
    def test_entry_is_fallback_even_when_its_token_is_not_an_ancestor(self):
        row=dict(type=2,links=[[3,0]],conditions=[node('AA',-1,less=1),node('BB',-2)],
                 choices=[['base'],['other']])
        result=select(row,{3:'CC'},{3:{'CC':dict(ancestors=['CC'])}})
        self.assertEqual(['base'],result['choices'])
        self.assertTrue(result['path'][0]['entry_fallback'])
        self.assertEqual(['other'],select(row,{3:'BB'})['choices'])

    def test_entry_is_not_replaced_with_a_parent_elsewhere_in_the_tree(self):
        row=dict(type=2,links=[[3,1]],conditions=[node('AA',-1,greater=1),node('BB',-2)],
                 choices=[['parent'],['entry']])
        self.assertEqual(['entry'],select(row,{3:'AA'})['choices'])

    def test_exact_match_precedes_descendant_and_missing_input_stays_missing(self):
        row=dict(type=2,links=[[3,0]],conditions=[node('AA',-1,greater=1),node('BB',-2)],
                 choices=[['base'],['child']])
        registry={3:{'AA':dict(ancestors=['AA']), 'BB':dict(ancestors=['BB','AA'])}}
        self.assertEqual(['base'],select(row,{3:'AA'},registry)['choices'])
        self.assertEqual(['child'],select(row,{3:'BB'},registry)['choices'])
        self.assertEqual(3,select(row,{},registry)['missing_dimension'])
        self.assertEqual('CC',select(row,{3:'CC'},registry)['unknown_token'])

    def test_fallback_follows_next_dimension_without_inventing_its_input(self):
        row=dict(type=2,links=[[3,0],[4,1]],conditions=[node('AA',2),node('BB',-1)],choices=[['clip']])
        result=select(row,{3:'CC'})
        self.assertEqual(4,result['missing_dimension'])
        self.assertTrue(result['path'][0]['entry_fallback'])
        self.assertEqual(['clip'],select(row,{3:'CC',4:'DD'})['choices'])

    def test_link_cycle_and_child_cycle_are_rejected(self):
        for n in (node('AA',1),node('AA',-1,less=0)):
            row=dict(type=2,links=[[3,0]],conditions=[n],choices=[['clip']])
            with self.assertRaisesRegex(ValueError,'cycle|Cycle'):
                select(row,{3:'BB'})


if __name__=='__main__':unittest.main()
