alter table reservations add constraint fk_reservation_room foreign key (room_id) references rooms (id);
alter table reservations add constraint fk_reservation_user foreign key (username) references app_users (username);
alter table reservations add constraint ck_reservation_interval check (ends_at > starts_at);
create index ix_reservation_room_start on reservations (room_id, starts_at);
