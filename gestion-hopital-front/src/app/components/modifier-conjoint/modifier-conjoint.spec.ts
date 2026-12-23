import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ModifierConjoint } from './modifier-conjoint';

describe('ModifierConjoint', () => {
  let component: ModifierConjoint;
  let fixture: ComponentFixture<ModifierConjoint>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ModifierConjoint],
    }).compileComponents();

    fixture = TestBed.createComponent(ModifierConjoint);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
