// Run with Node 22+ and the MCTest dev client at the title screen, using default configs and English.
import assert from 'node:assert/strict'
import { setTimeout as wait } from 'node:timers/promises'

const [loader, port = '25599'] = process.argv.slice(2)
assert.ok(['fabric', 'neoforge'].includes(loader), 'Usage: node scripts/test-skills.mjs fabric|neoforge [port]')
const socket = new WebSocket('ws://127.0.0.1:' + Number(port) + '/')
await new Promise((resolve, reject) => {
    socket.onopen = resolve
    socket.onerror = () => reject(new Error('Unable to connect to MCTest'))
})

let sequence = 0
function call(method, params = {}) {
    return new Promise((resolve, reject) => {
        const id = String(++sequence)
        const timer = setTimeout(() => reject(new Error('Timed out during ' + method)), 90000)
        socket.onmessage = event => {
            const reply = JSON.parse(event.data)
            if (reply.id !== id) return
            clearTimeout(timer)
            if (reply.error) reject(new Error(JSON.stringify(reply.error)))
            else resolve(reply.result)
        }
        socket.send(JSON.stringify({ id, method, params }))
    })
}

async function command(command, expected, ticks = 8) {
    const result = await call('command', { command, ticks })
    const text = result.output.map(line => line.text).join('\n')
    if (expected) assert.match(text, expected, command + ' returned ' + text)
}

try {
    const status = await call('status')
    assert.equal(status.minecraftVersion, '1.21.1')
    assert.equal(status.loader.toLowerCase(), loader)
    assert.equal(status.state, 'title')
    assert.equal(status.overlay, null)
    assert.ok(status.mods.some(mod => mod.id === 'experienceskills'))
    const name = 'SkillsTest-' + Date.now()
    const world = await call('world.create', { name, flat: true, cheats: true, structures: false })
    assert.equal(world.state, 'in-world')
    console.log(loader, name)

    await command('experienceskills set @s fishing_luck 5 levels')
    await command('attribute @s experienceskills:fishing_luck get', /is 4(\.0+)?/)
    await command('experienceskills set @s walking_speed 50 levels', /Perk Unlocked/)
    await command('attribute @s minecraft:generic.step_height get', /is 1\.1/)
    await call('keybind', { name: 'key.experienceskills.open_skills_screen' })
    await wait(500)
    assert.equal((await call('snapshot')).screen.simpleName, 'SkillsScreen')
    await call('closeScreen')

    await command('gamemode survival')
    await command('give @s glass_bottle')
    await command('experienceskills bottle walking_speed', /Stored 100 Walking Speed XP/)
    await command('data get entity @s SelectedItem', /experienceskills:stored_xp": 100/)
    await call('look', { yaw: 0, pitch: 90 })
    await call('useItem')
    await wait(1600)
    await command('experienceskills query @s walking_speed levels', /has 50 experience levels/)
    await command('experienceskills transfer walking_speed fishing_luck 20', /10 points arrived/)
    await command('experienceskills query @s fishing_luck points', /has 10 experience points/)
    await command('summon experienceskills:fishing_luck_experience_orb ~ ~ ~ {Value:7s}', /Summoned/, 30)
    await command('experienceskills query @s fishing_luck levels', /has 6 experience levels/)

    await command('setblock ~2 ~ ~ brewing_stand{Fuel:10b,Items:[{Slot:0b,id:"minecraft:potion",count:1,components:{"minecraft:potion_contents":{potion:"minecraft:awkward"}}},{Slot:3b,id:"minecraft:experience_bottle",count:1}]}')
    await command('tick sprint 430t')
    await wait(2000)
    await command('data get block ~2 ~ ~ Items', /experienceskills:skill_insight/)
    await command('damage @s 10 minecraft:generic', /Applied/, 40)
    await command('experienceskills query @s vitality points', /has 5 experience points/)
    await command('effect give @s minecraft:instant_health 1 3')
    await command('effect give @s experienceskills:skill_insight 60')
    await command('damage @s 10 minecraft:generic', /Applied/, 40)
    await command('experienceskills query @s vitality points', /has 8 experience points/)

    await call('world.leave')
    await call('world.join', { name: world.levelId })
    await command('experienceskills query @s fishing_luck levels', /has 6 experience levels/)
    await command('attribute @s experienceskills:fishing_luck get', /is 4\.8/)
    await call('world.leave')
    console.log(loader, 'PASS')
} finally {
    socket.close()
}
