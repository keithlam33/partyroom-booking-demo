create table users (
  id bigserial primary key,
  email varchar(255) not null unique,
  password_hash varchar(255) not null,
  role varchar(50) not null,
  created_at timestamp not null,
  updated_at timestamp not null
);

create table member_profiles (
  id bigserial primary key,
  user_id bigint not null unique references users(id),
  join_date date not null,
  phone_number varchar(50),
  display_name varchar(100),
  discount_rate numeric(5,4) not null default 0,
  created_at timestamp not null,
  updated_at timestamp not null
);

create table room_settings (
  id bigserial primary key,
  room_name varchar(100) not null,
  base_hourly_price numeric(10,2) not null,
  deposit_amount numeric(10,2) not null,
  max_capacity integer not null,
  address varchar(255),
  contact_phone varchar(50),
  business_hours_start time not null,
  business_hours_end time not null,
  created_at timestamp not null,
  updated_at timestamp not null
);

create table bookings (
  id bigserial primary key,
  public_reference varchar(36) not null unique,
  user_id bigint references users(id),
  customer_name varchar(100) not null,
  email varchar(255) not null,
  phone_number varchar(50) not null,
  number_of_people integer not null,
  start_time timestamp not null,
  end_time timestamp not null,
  status varchar(50) not null,
  estimated_total_price numeric(10,2) not null,
  discount_rate_applied numeric(5,4) not null default 0,
  deposit_amount numeric(10,2) not null,
  payment_deadline timestamp not null,
  notes varchar(500),
  admin_note varchar(500),
  created_at timestamp not null,
  confirmed_at timestamp,
  cancelled_at timestamp
);

create table booking_blocks (
  id bigserial primary key,
  booking_id bigint not null references bookings(id),
  block_start_time timestamp not null,
  created_at timestamp not null
);

create index idx_booking_blocks_block_start_time on booking_blocks(block_start_time);

create table payment_proofs (
  id bigserial primary key,
  booking_id bigint not null references bookings(id),
  file_url varchar(500) not null,
  payment_reference varchar(100),
  submitted_at timestamp not null,
  reviewed_at timestamp,
  review_note varchar(500)
);

create table reviews (
  id bigserial primary key,
  booking_id bigint references bookings(id),
  user_id bigint references users(id),
  rating integer not null,
  comment varchar(1000),
  created_at timestamp not null
);
