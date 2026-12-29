give @s minecraft:stick[minecraft:item_model="necropolis:o_linterna",minecraft:item_name={text:"Linterna",color:"yellow"},minecraft:custom_data={nz_linterna:1b},minecraft:max_stack_size=1]
give @s minecraft:bundle[minecraft:item_name={text:"Mochila"}]
give @s minecraft:bread 8
loot give @s loot necropolis:botin
give @s minecraft:paper[minecraft:item_name={text:"Mapa del metro",color:"aqua"},minecraft:custom_data={nz_mapa:1b},minecraft:enchantment_glint_override=true,minecraft:max_stack_size=1]
give @s minecraft:written_book[minecraft:written_book_content={title:"Guía de supervivencia",author:"Radio Necrópolis",pages:["1. Clic derecho con la linterna la enciende.\n2. Bebe agua: tienes sed.\n3. El mapa del metro te dice dónde está la estación.","4. /companero llama a tu compañero.\n5. En las piedras imán hay ascensores: clic derecho.\n6. Cada 7 días llega la gran horda.","7. /function necropolis:menu abre las opciones."]}]
give @s minecraft:potion[potion_contents={potion:"minecraft:water"},item_name={text:"Botella de agua",color:"aqua"}] 3
function necropolis:kit_base
function necropolis:kit_record
