import 'package:flutter/material.dart';
import 'screens/auth_navigator.dart';

void main() {
  runApp(const ConnectEduApp());
}

class ConnectEduApp extends StatelessWidget {
  const ConnectEduApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'ConnectEdu',
      debugShowCheckedModeBanner: false,
      theme: ThemeData(
        primarySwatch: Colors.blue,
      ),
      home: const AuthNavigator(),
    );
  }
}