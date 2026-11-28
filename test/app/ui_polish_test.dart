import 'package:flutter_riverpod/flutter_riverpod.dart';
import 'package:flutter_test/flutter_test.dart';
import 'package:material_ui/material_ui.dart';
import 'package:toecly/app/providers.dart';
import 'package:toecly/app/toecly_app.dart';
import 'package:toecly/core/widgets/count_up.dart';
import 'package:toecly/data/exercises/exercise_repository.dart';
import 'package:toecly/data/storage/local_store.dart';

void main() {
  testWidgets('CountUp starts at zero and ends on the real value', (tester) async {
    await tester.pumpWidget(MaterialApp(home: CountUp(builder: (t) => '${(80 * t).round()}%')));
    expect(find.text('0%'), findsOneWidget);
    await tester.pumpAndSettle();
    expect(find.text('80%'), findsOneWidget);
  });

  testWidgets('sliding a finger along the navigation bar changes tab', (tester) async {
    tester.view.physicalSize = const Size(400, 800);
    tester.view.devicePixelRatio = 1;
    addTearDown(tester.view.reset);
    tester.platformDispatcher.localesTestValue = [const Locale('en')];
    addTearDown(tester.platformDispatcher.clearLocalesTestValue);
    await tester.pumpWidget(
      ProviderScope(
        overrides: [
          localStoreProvider.overrideWithValue(InMemoryStore()),
          exerciseRepositoryProvider.overrideWithValue(ExerciseRepository(() async => [])),
        ],
        child: const ToeclyApp(),
      ),
    );
    await tester.pumpAndSettle();

    final gesture = await tester.startGesture(tester.getCenter(find.text('Home').last));
    await gesture.moveBy(const Offset(120, 0)); // two tabs to the right
    await gesture.moveBy(const Offset(120, 0));
    await gesture.up();
    await tester.pumpAndSettle();
    expect(find.text('No missed question to review. Well done!'), findsOneWidget);
  });
}
