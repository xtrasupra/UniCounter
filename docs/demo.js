const sky = document.querySelector('.space');
for (let i = 0; i < 80; i++) {
  const angle = 2.4 * i;
  const radius = 180 + (i * 73) % 252;
  const x = radius * Math.cos(angle), y = radius * Math.sin(angle);
  if (x < -230 && Math.abs(y) < 225) continue;
  const mark = document.createElement('span');
  mark.className = 'star';
  mark.textContent = '+';
  mark.style.cssText = 'left:' + (470 + x) + 'px;top:' + (470 + y) + 'px;font-size:' +
    (9 + i % 5 * 5) + 'px;opacity:' + (.2 + i % 4 * .2);
  sky.append(mark);
}

const examples = [
  { title: 'Стаканы воды', icon: 'water', color: '#85caff', button: '#2475c0', value: 5, max: 8, step: 1 },
  { title: 'Страницы', icon: 'book', color: '#70e6c1', button: '#0b886f', value: 42, goal: 40, step: 5 },
  { title: 'Отжимания', icon: 'gym', color: '#bda7ff', button: '#7754c2', value: 12, goal: 15, step: 1 }
];

const tip = document.querySelector('.tip');
const resets = examples.map(({title, icon, color, button, value, max, step, goal}) => {
  const box = document.createElement('div');
  box.className = 'counter';
  box.style.setProperty('--color', color);
  box.style.setProperty('--button', button);
  box.innerHTML = `
    <div class="label"><svg aria-hidden="true"><use href="#${icon}"/></svg>${title}</div>
    <div class="values">
      <output aria-label="${title}"></output>
      <button aria-label="${title}, минус один"><svg><use href="#minus"/></svg></button>
      <button class="${step > 1 ? 'step' : ''}" aria-label="${title}, прибавить ${step}"><svg><use href="#plus"/></svg>${step > 1 ? '+' + step : ''}</button>
    </div>
    ${max ? '<div class="track"><i></i></div>' : ''}`;
  document.querySelector('#examples').append(box);
  const number = box.querySelector('output');
  const [less, more] = box.querySelectorAll('button');
  function show(n, animate = true) {
    value = Math.max(0, Math.min(n, max || 99999));
    number.textContent = value;
    number.style.fontSize = value >= 10000 ? '26px' : '';
    less.disabled = !value;
    more.disabled = value === (max || 99999);
    box.classList.toggle('reached', value >= (max || goal));
    if (max) box.querySelector('.track i').style.width = value / max * 100 + '%';
    if (!animate) return;
    if (!matchMedia('(prefers-reduced-motion: reduce)').matches) {
      number.animate([{transform:'translateY(3px)',opacity:.5},{transform:'none',opacity:1}], {duration:160});
    }
    tip.textContent = max ? (value === max ? 'Цель достигнута! 8 из 8' : 'До цели осталось ' + (max-value) + ' из 8') :
      (value >= goal ? 'Число меняет цвет от ' + goal : 'Цвет изменится при ' + goal);
  }
  less.addEventListener('click', () => show(value-1));
  more.addEventListener('click', () => show(value+step));
  show(value, false);
  return () => show(0, false);
});
document.querySelector('.phone-head button').addEventListener('click', () => {
  resets.forEach(reset => reset());
  tip.textContent = 'Счётчики сброшены';
});
document.querySelector('.watch').addEventListener('click', () => {
  document.querySelector('video').play().catch(() => {});
});
