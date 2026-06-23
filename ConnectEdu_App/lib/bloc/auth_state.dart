part of 'auth_bloc.dart';

abstract class AuthState extends Equatable {
  const AuthState();
  @override
  List<Object> get props => [];
}

class AuthInitial extends AuthState {}

class AuthLoading extends AuthState {}

class AuthAuthenticated extends AuthState {
  final User user;

  final bool isUpdating;

  const AuthAuthenticated({required this.user, this.isUpdating = false}); // Add default value

  @override
  List<Object> get props => [user, isUpdating];

  AuthAuthenticated copyWith({
    Users? users,
    bool? isUpdating,
  }) {
    return AuthAuthenticated(
      user: user ?? this.user,
      isUpdating: isUpdating ?? this.isUpdating,
    );
  }
}

class AuthUnauthenticated extends AuthState {}

class AuthFailure extends AuthState {
  final String error;
  const AuthFailure({required this.error});

  @override
  List<Object> get props => [error];


}


class AuthUpdateSuccess extends AuthAuthenticated {
  const AuthUpdateSuccess({required super.user}) : super(isUpdating: false);
}

class AuthUpdateFailure extends AuthAuthenticated {
  final String error;
  const AuthUpdateFailure({required this.error, required super.user}) : super(isUpdating: false);

  @override
  List<Object> get props => [users, isUpdating, error];
}

