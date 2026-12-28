// Isolated integration fixture, never included in the production mod or user instance.
ServerEvents.recipes(event => {
    event.remove({id: 'minecraft:gold_nugget'});
    event.shapeless('2x minecraft:gold_ingot', ['minecraft:dirt']).id('otherpack:catalog_changed');
    event.shapeless('minecraft:diamond', ['minecraft:cobblestone']).id('otherpack:catalog_removed');
    event.shaped('destiny2mod:enhancement_core', ['II', 'II'], {I: 'minecraft:iron_ingot'}).id('otherpack:catalog_core');
});
