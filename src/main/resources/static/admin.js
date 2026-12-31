const field = id => document.getElementById(id);
const roomNames = new Map();

const period = r => `${time(r.startsAt)}–${time(r.endsAt)}`;
const post = (label, path, done) => button(label, () => attempt(async () => {
  await api(path, { method: 'POST' });
  return done;
}));

async function loadRooms() {
  const rooms = await api('/api/rooms');
  for (const room of rooms) {
    if (!roomNames.has(room.id)) field('room').append(new Option(room.name, room.id));
    roomNames.set(room.id, room.name);
  }
  field('rooms').replaceChildren(...rooms.map(room => row(
    room.name, String(room.capacity), room.active ? 'Open' : 'Closed',
    room.active
      ? post('Close', `/api/admin/rooms/${room.id}/close`, `${room.name} is closed for new reservations.`)
      : post('Reopen', `/api/admin/rooms/${room.id}/reopen`, `${room.name} is open again.`))));
}

async function loadWaiting() {
  const waiting = await api('/api/admin/approvals');
  field('waiting').replaceChildren(...waiting.map(r => {
    const actions = document.createDocumentFragment();
    actions.append(
      post('Approve', `/api/admin/approvals/${r.id}/approve`, 'Request approved.'), ' ',
      post('Reject', `/api/admin/approvals/${r.id}/reject`, 'Request rejected.'));
    return row(roomNames.get(r.roomId), day(r.startsAt), period(r), r.username, actions);
  }));
  field('none-waiting').hidden = waiting.length > 0;
}

async function loadReservations() {
  field('reservations').replaceChildren(); // never show the rows of the previous filter
  field('none').hidden = true;
  if (!field('date').value) return;
  const query = new URLSearchParams({ date: field('date').value });
  if (field('room').value) query.set('roomId', field('room').value);
  const found = await api(`/api/admin/reservations?${query}`);
  field('reservations').replaceChildren(...found.map(r => {
    const open = r.status === 'CONFIRMED' || r.status === 'PENDING';
    return row(roomNames.get(r.roomId), period(r), r.username, statusLabel(r.status),
      open ? post('Cancel', `/api/reservations/${r.id}/cancel`, 'Reservation cancelled.') : '');
  }));
  field('none').hidden = found.length > 0;
}

async function changeFilter() {
  showMessage('', true);
  try {
    await loadReservations();
  } catch (error) {
    showMessage(error.message, false);
  }
}

async function refresh() {
  await loadRooms();
  await Promise.all([loadWaiting(), loadReservations()]);
}

async function attempt(action) {
  try {
    showMessage(await action(), true);
  } catch (error) {
    showMessage(error.message, false);
  }
  await refresh();
}

field('filter').addEventListener('submit', event => event.preventDefault());
field('filter').addEventListener('change', changeFilter);
field('sign-out').addEventListener('click', signOut);

field('date').value = new Date().toLocaleDateString('sv'); // sv gives yyyy-mm-dd
refresh().catch(error => showMessage(error.message, false));
