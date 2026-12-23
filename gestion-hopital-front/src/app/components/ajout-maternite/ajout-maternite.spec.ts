import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AjoutMaternite } from './ajout-maternite';

describe('AjoutMaternite', () => {
  let component: AjoutMaternite;
  let fixture: ComponentFixture<AjoutMaternite>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AjoutMaternite],
    }).compileComponents();

    fixture = TestBed.createComponent(AjoutMaternite);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
