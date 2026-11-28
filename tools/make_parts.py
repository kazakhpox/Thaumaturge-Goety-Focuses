"""Generates the goety_focuses:<school> Thaumaturge spell parts and their lang entries.
usage: python3 tools/make_parts.py src/main/resources"""
import json, os, sys
R = sys.argv[1]
# school: (aspect, colour, icon, fx, english name, russian name)
SCHOOLS = {
    'necromancy': ('perditio', 0x6FD3B5, 'curse', 'curse', 'Necromancy', 'Некромантия'),
    'nether': ('ignis', 0xFF6A1F, 'fire', 'flame', 'Nether Magic', 'Магия Незера'),
    'ill': ('ordo', 0x8C8C8C, 'bolt', 'spark', 'Illager Magic', 'Магия иллагеров'),
    'frost': ('aqua', 0x9EE6FF, 'frost', 'frost', 'Frost Magic', 'Магия мороза'),
    'geomancy': ('terra', 0x8B6B3D, 'earth', 'pebble', 'Geomancy', 'Геомантия'),
    'wind': ('aer', 0xE8F5F0, 'air', 'gust', 'Wind Magic', 'Магия ветра'),
    'storm': ('aer', 0xFFE45C, 'bolt', 'spark', 'Storm Magic', 'Магия бури'),
    'abyss': ('aqua', 0x2A6FB0, 'rift', 'bubble', 'Abyss Magic', 'Магия бездны'),
    'wild': ('terra', 0x5DBB3F, 'harvest', 'leaf', 'Wild Magic', 'Дикая магия'),
    'void': ('perditio', 0x9B4DCA, 'rift', 'rift', 'Void Magic', 'Магия пустоты'),
    'none': ('ordo', 0xC8A2FF, 'primal', 'sparkle', 'Goety Magic', 'Магия Goety'),
}
en, ru = {}, {}
for s, (aspect, color, icon, fx, en_name, ru_name) in SCHOOLS.items():
    d = os.path.join(R, 'data/goety_focuses/thaumaturge/spell_part'); os.makedirs(d, exist_ok=True)
    with open(os.path.join(d, s + '.json'), 'w') as f:
        json.dump({
            'behavior': {'type': 'goety_focuses:goety_spell'},
            'icon': f'thaumaturge:textures/foci/{icon}.png',
            'color': color,
            'complexity': 1,
            'aspect': f'thaumaturge:{aspect}',
            'hidden': True,
            'fx': f'thaumaturge:{fx}',
        }, f, indent=2)
    en[f'spell.goety_focuses.{s}.name'] = en_name
    en[f'spell.goety_focuses.{s}.desc'] = 'Casts the spell of the socketed Goety focus, paid in vis instead of soul energy.'
    ru[f'spell.goety_focuses.{s}.name'] = ru_name
    ru[f'spell.goety_focuses.{s}.desc'] = 'Творит заклинание вставленного фокуса Goety, расплачиваясь висом вместо энергии душ.'
l = os.path.join(R, 'assets/goety_focuses/lang'); os.makedirs(l, exist_ok=True)
json.dump(en, open(os.path.join(l, 'en_us.json'), 'w', encoding='utf-8'), indent=2, ensure_ascii=False)
json.dump(ru, open(os.path.join(l, 'ru_ru.json'), 'w', encoding='utf-8'), indent=2, ensure_ascii=False)
print('ok')
