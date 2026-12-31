const field = id => document.getElementById(id);
const roomNames = new Map();

async function loadRooms() {
  for (const room of await api('/api/rooms')) {
    roomNames.set(room.id, room.name);
    if (!room.active) continue;
    const label = `${room.name} (${room.capacity} seats)`;
    field('room').append(new Option(label, room.id));
  }
}

async function loadAvailability() {
  field('free').textContent = ''; // never show the times of the previous selection
  if (!field('room').value || !field('date').value) return;
  const { free } = await api(`/api/rooms/${field('room').value}/availability?date=${field('date').value}`);
  field('free').textContent = free.length
    ? free.map(slot => `${time(slot.start)}–${time(slot.end)}`).join(', ')
    : 'no free time';
}

async function changeSelection() {
  showMessage('', true);
  try {
    await loadAvailability();
  } catch (error) {
    showMessage(error.message, false);
  }
}

async function loadMine() {
  const mine = await api('/api/reservations/mine');
  field('mine').replaceChildren(...mine.map(r => {
    const open = r.status === 'CONFIRMED' || r.status === 'PENDING';
    return row(
      roomNames.get(r.roomId), day(r.startsAt), `${time(r.startsAt)}–${time(r.endsAt)}`, statusLabel(r.status),
      open ? button('Cancel', () => attempt(async () => {
        await api(`/api/reservations/${r.id}/cancel`, { method: 'POST' });
        return 'Reservation cancelled.';
      })) : '');
  }));
  field('none').hidden = mine.length > 0;
}

// Runs an action, shows its result and refreshes the lists either way.
async function attempt(action) {
  try {
    showMessage(await action(), true);
  } catch (error) {
    showMessage(error.message, false);
  }
  await Promise.all([loadAvailability(), loadMine()]);
}

field('booking').addEventListener('submit', event => {
  event.preventDefault();
  attempt(async () => {
    const date = field('date').value;
    const saved = await api('/api/reservations', {
      method: 'POST',
      body: {
        roomId: Number(field('room').value),
        startsAt: `${date}T${field('from').value}`,
        endsAt: `${date}T${field('to').value}`
      }
    });
    return saved.status === 'PENDING'
      ? 'Request sent. An administrator has to approve it.'
      : 'Reservation confirmed.';
  });
});
field('room').addEventListener('change', changeSelection);
field('date').addEventListener('change', changeSelection);
field('sign-out').addEventListener('click', signOut);

async function start() {
  const me = await api('/api/me');
  field('user').textContent = me.displayName;
  field('admin-link').hidden = me.role !== 'ADMIN';
  field('date').value = new Date().toLocaleDateString('sv'); // sv gives yyyy-mm-dd
  await loadRooms();
  await Promise.all([loadAvailability(), loadMine()]);
}
start().catch(error => showMessage(error.message, false));
