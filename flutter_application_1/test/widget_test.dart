import 'package:flutter_test/flutter_test.dart';
import 'package:flutter_application_1/main.dart';

void main() {
  testWidgets('Login screen smoke test', (WidgetTester tester) async {
    // Build the root widget:
    await tester.pumpWidget(const SkibidiHawksApp());

    // Since you're starting on the AuthPage, look for your sign‑in button:
    expect(find.text('Sign in with Google'), findsOneWidget);

    // (Optional) Tap it to ensure it's tappable:
    await tester.tap(find.text('Sign in with Google'));
    await tester.pump();
    // but this verifies the button exists and handles taps.
  });
}
